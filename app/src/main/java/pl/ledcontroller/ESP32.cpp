#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <FastLED.h>
#include <Preferences.h>

#define SERVICE_UUID           "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"
#define CHARACTERISTIC_UUID_RX "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"

// Advertising settings
#define ADVERTISING_DURATION 120000 // 2 minutes in milliseconds

//Led
#define LED_PIN_ID0 12
#define LED_NUM_ID0 7
#define LED_TYPE_ID0 WS2811
#define LED_ORDER_ID0 BRG

#define LED_PIN_ID1 13
#define LED_NUM_ID1 60
#define LED_TYPE_ID1 WS2812B
#define LED_ORDER_ID1 GRB

#define STRIPS_NUMBER 2

//Button
#define BUTTONS_NUMBER 2
uint8_t buttonDelay = 70;

CRGB leds_ID0[LED_NUM_ID0];
CRGB leds_ID1[LED_NUM_ID1];

void processCommand(uint8_t* data, size_t length);

struct LedStrip {
    // uint8_t id;
    uint8_t h;
    uint8_t s;
    uint8_t v;
    bool isOn;
    CRGB* leds;
    const uint8_t numTotalLeds;
    uint8_t numActiveLeds;
    uint8_t animation;
};

struct Button {
    uint8_t h;
    uint8_t s;
    uint8_t v;
    uint8_t isSwitch; // switch == opto
    bool state;
    bool prevState;
    const uint8_t pin;
    uint8_t time;
    uint8_t action;
    uint8_t animation;
    bool ledIds[STRIPS_NUMBER];
};

LedStrip ledStrips[STRIPS_NUMBER] = {
        {0, 0, 0, false, leds_ID0, LED_NUM_ID0, LED_NUM_ID0, 0},
        {0, 0, 0, false, leds_ID1, LED_NUM_ID1, LED_NUM_ID1, 0}
};

Button buttons[STRIPS_NUMBER] = {
        {0, 0, 0, false, HIGH, HIGH, 25, 0, 0, 0, {false, false}},
        {0, 0, 0, false, HIGH, HIGH, 26, 0, 0, 0, {false, false}}
};

BLEServer* pServer = NULL;
bool deviceConnected = false;
bool oldDeviceConnected = false;
Preferences preferences;

uint8_t gHue = 0;

// Advertising state management
unsigned long startupTime = 0;
bool advertisingStopped = false;

void saveLedStrips() {
    for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
        char key[15];

        sprintf(key, "strip_%d_h", i);
        preferences.putUChar(key, ledStrips[i].h);

        sprintf(key, "strip_%d_s", i);
        preferences.putUChar(key, ledStrips[i].s);

        sprintf(key, "strip_%d_v", i);
        preferences.putUChar(key, ledStrips[i].v);

        sprintf(key, "strip_%d_isOn", i);
        preferences.putBool(key, ledStrips[i].isOn);

        sprintf(key, "strip_%d_actLed", i);
        preferences.putUChar(key, ledStrips[i].numActiveLeds);

        sprintf(key, "strip_%d_anim", i);
        preferences.putUChar(key, ledStrips[i].animation);
    }
}

void loadLedStrips() {
    for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
        char key[15];

        sprintf(key, "strip_%d_h", i);
        ledStrips[i].h = preferences.getUChar(key);

        sprintf(key, "strip_%d_s", i);
        ledStrips[i].s = preferences.getUChar(key);

        sprintf(key, "strip_%d_v", i);
        ledStrips[i].v = preferences.getUChar(key);

        sprintf(key, "strip_%d_isOn", i);
        ledStrips[i].isOn = preferences.getBool(key);

        sprintf(key, "strip_%d_actLed", i);
        ledStrips[i].numActiveLeds = preferences.getUChar(key, ledStrips[i].numTotalLeds);

        sprintf(key, "strip_%d_anim", i);
        ledStrips[i].animation = preferences.getUChar(key);
    }
}

void saveButtons() {
    for (uint8_t i = 0; i < BUTTONS_NUMBER; i++) {
        char key[15];

        sprintf(key, "btn_%d_h", i);
        preferences.putUChar(key, buttons[i].h);

        sprintf(key, "btn_%d_s", i);
        preferences.putUChar(key, buttons[i].s);

        sprintf(key, "btn_%d_v", i);
        preferences.putUChar(key, buttons[i].v);

        sprintf(key, "btn_%d_switch", i);
        preferences.putUChar(key, buttons[i].isSwitch);

        sprintf(key, "btn_%d_time", i);
        preferences.putUChar(key, buttons[i].time);

        sprintf(key, "btn_%d_action", i);
        preferences.putUChar(key, buttons[i].action);

        sprintf(key, "btn_%d_anim", i);
        preferences.putUChar(key, buttons[i].animation);

        // Save which LED strips this button controls
        for (uint8_t j = 0; j < STRIPS_NUMBER; j++) {
            sprintf(key, "btn_%d_led_%d", i, j);
            preferences.putBool(key, buttons[i].ledIds[j]);
        }
    }
}

void loadButtons() {
    for (uint8_t i = 0; i < BUTTONS_NUMBER; i++) {
        char key[15];

        // Skip loading the pin value since it's const
        sprintf(key, "btn_%d_h", i);
        buttons[i].h = preferences.getUChar(key);

        sprintf(key, "btn_%d_s", i);
        buttons[i].s = preferences.getUChar(key);

        sprintf(key, "btn_%d_v", i);
        buttons[i].v = preferences.getUChar(key);

        sprintf(key, "btn_%d_switch", i);
        buttons[i].isSwitch = preferences.getUChar(key);

        sprintf(key, "btn_%d_time", i);
        buttons[i].time = preferences.getUChar(key);

        sprintf(key, "btn_%d_action", i);
        buttons[i].action = preferences.getUChar(key);

        sprintf(key, "btn_%d_anim", i);
        buttons[i].animation = preferences.getUChar(key);

        // Load which LED strips this button controls
        for (uint8_t j = 0; j < STRIPS_NUMBER; j++) {
            sprintf(key, "btn_%d_led_%d", i, j);
            buttons[i].ledIds[j] = preferences.getBool(key, buttons[i].ledIds[j]);
        }
    }
}

// Stop BLE advertising
void stopAdvertising() {
    pServer->getAdvertising()->stop();
    advertisingStopped = true;
    Serial.println("BLE advertising stopped permanently");
}

// BLE server callbacks
class MyServerCallbacks: public BLEServerCallbacks {
    void onConnect(BLEServer* pServer) {
        deviceConnected = true;
        Serial.println("Device connected");
    };

    void onDisconnect(BLEServer* pServer) {
        deviceConnected = false;
        Serial.println("Device disconnected");
        // Do not restart advertising after disconnect - we only advertise for the initial period
    }
};

// BLE characteristic callbacks
class MyCallbacks: public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic *pCharacteristic) {
        // Get value as byte array directly
        uint8_t* data = pCharacteristic->getData();
        size_t length = pCharacteristic->getLength();

        if (length > 0) {
            Serial.print("Received Value: ");
            for (uint8_t i = 0; i < length; i++) {
                Serial.print(data[i], DEC);
                Serial.print(" ");
            }
            Serial.println();

            // Process the command based on received byte array
            processCommand(data, length);
        }
    }
};

void setup() {
    FastLED.addLeds<LED_TYPE_ID0, LED_PIN_ID0, LED_ORDER_ID0>(leds_ID0, LED_NUM_ID0);
    FastLED.addLeds<LED_TYPE_ID1, LED_PIN_ID1, LED_ORDER_ID1>(leds_ID1, LED_NUM_ID1);
    fill_solid(leds_ID0, LED_NUM_ID0, CRGB::Black);
    fill_solid(leds_ID1, LED_NUM_ID1, CRGB::Black);
    FastLED.show();

    // Initialize serial for debugging
    Serial.begin(115200);
    Serial.println("Starting BLE LED Controller");

    preferences.begin("ledcontrol", false);
    loadLedStrips();
    loadButtons();

    for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
        if (ledStrips[i].isOn) {
            if (ledStrips[i].animation == 0) {
                fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds,
                           CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
            }
            // Animations will be handled in the main loop
        }
    }

    // Initialize BLE
    BLEDevice::init("ESP32 LED Controller");

    // Create the BLE Server
    pServer = BLEDevice::createServer();
    pServer->setCallbacks(new MyServerCallbacks());

    // Create the BLE Service
    BLEService *pService = pServer->createService(SERVICE_UUID);

    // Create RX Characteristic (for receiving data only)
    BLECharacteristic *pRxCharacteristic = pService->createCharacteristic(
            CHARACTERISTIC_UUID_RX,
            BLECharacteristic::PROPERTY_WRITE);
    pRxCharacteristic->setCallbacks(new MyCallbacks());

    // Start the service
    pService->start();

    // Start advertising
    pServer->getAdvertising()->start();
    Serial.println("BLE server is advertising for 2 minutes. After that, advertising will stop.");

    // Record the startup time
    startupTime = millis();
    advertisingStopped = false;

    // button
    pinMode(buttons[0].pin, INPUT_PULLUP);
    pinMode(buttons[1].pin, INPUT_PULLUP);
}

void loop() {
    unsigned long currentMillis = millis();

    // Handle BLE connection events
    if (deviceConnected && !oldDeviceConnected) {
        // Connected
        oldDeviceConnected = deviceConnected;
        Serial.println("Connected to central device");
    }

    if (!deviceConnected && oldDeviceConnected) {
        // Disconnected
        oldDeviceConnected = deviceConnected;
        Serial.println("Disconnected from central device");
        // Do not restart advertising after disconnect
        delay(500); // Give the bluetooth stack the chance to get things ready
        pServer->startAdvertising(); // Restart advertising
        Serial.println("Restarted advertising");
        // //////////////////////
    }

    // Check if it's time to stop advertising (after 2 minutes from startup)
    if (!advertisingStopped && (currentMillis - startupTime >= ADVERTISING_DURATION)) {
        stopAdvertising();
    }

    // Process LED animations
    for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
        // if (ledStrips[i].isOn == true) {
        switch(ledStrips[i].animation) {
            case 1:
                rainbow(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
            case 2:
                cylon(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
            case 3:
                confetti(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
            case 4:
                bpm(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
            case 5:
                juggle(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
            case 6:
                sinelon(ledStrips[i].leds, ledStrips[i].numTotalLeds);
                break;
        }
        // }
    }

    // Button
    for (uint8_t i = 0; i < BUTTONS_NUMBER; i++) {
        processButtonState(buttons[i]);
    }

    FastLED.show();

    EVERY_N_MILLISECONDS(20) {
        gHue++;
    }
    delay(10);
}

// Process received command from BLE
void processCommand(uint8_t* data, size_t length) {
    // Check command format
    // if (length < 1) return;

    Serial.println("=== HSV Data Received ===");
    Serial.print("Data length: ");
    Serial.println(length);
    Serial.print("Raw bytes: ");
    for(uint8_t i = 0; i < length; i++) {
        Serial.print(data[i], HEX);
        Serial.print(" ");
    }
    Serial.println();
    Serial.println();

    uint8_t command = data[0];

    switch(command) {
        case 1: // Control HSV - 6 bytes: [command, id, hue, saturation, value, activeLeds]
            ledStrips[data[1]].h = data[2];
            ledStrips[data[1]].s = data[3];
            ledStrips[data[1]].v = data[4];
            ledStrips[data[1]].isOn = true;
            ledStrips[data[1]].animation = 0;
            // if (data[5] > ledStrips[data[1]].numTotalLeds) {
            //   ledStrips[data[1]].numActiveLeds = ledStrips[data[1]].numTotalLeds;
            // } else {
            //   ledStrips[data[1]].numActiveLeds = data[5];
            // }
            ledStrips[data[1]].numActiveLeds = data[5];
            fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numTotalLeds, CRGB::Black);
            fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numActiveLeds, CHSV( ledStrips[data[1]].h,  ledStrips[data[1]].s,  ledStrips[data[1]].v));
            Serial.print("HSV updated - number of active leds ");
            Serial.print(ledStrips[data[1]].numActiveLeds);
            Serial.println(data[5]);
            break;
        case 2: // Switch off - 2 bytes [command, id]
            ledStrips[data[1]].isOn = false;
            fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numTotalLeds, CRGB::Black);
            Serial.println("Switched Off");
            Serial.println();
            break;
        case 3: // Animation - 3 bytes [command, id, animation id]
            // ledStrips[data[1]].isOn = true;
            ledStrips[data[1]].animation = data[2];
            Serial.println("Animation");
            break;
        case 4: // All strips [command, hue, saturation, value]
            for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                ledStrips[i].isOn = true;
                ledStrips[i].animation = 0;
                fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CHSV( data[1], data[2], data[3]));
                Serial.println("Color all");
            }
            break;
        case 5: // Switch off  all - 1 byte [command]
            for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                ledStrips[i].isOn = false;
                fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
            }
            Serial.println("Switched Off all");
            break;
        case 6: // Animation - 2 bytes [command, animation id]
            for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                // ledStrips[i].isOn = true;
                ledStrips[i].animation = data[1];
            }
            Serial.println("Animation");
            break;
        case 7: // Button - [command, id, hue, saturation, value, type, time, action, animation, [ledIdList]]
            buttons[data[1]].h = data[2];
            buttons[data[1]].s = data[3];
            buttons[data[1]].v = data[4];
            buttons[data[1]].isSwitch = data[5];
            buttons[data[1]].time = data[6];
            buttons[data[1]].action = data[7];
            buttons[data[1]].animation = data[8];
            for(uint8_t i = 2; i < STRIPS_NUMBER; i++) {
                buttons[data[1]].ledIds[i] = false;
            }
            for(uint8_t i = 9; i < length; i++) {
                buttons[data[1]].ledIds[data[i]] = true;
            }
            Serial.println("Button updated");
            saveButtons();
            break;
        default:
            Serial.println("Unknown command");
            break;
    }
    saveLedStrips();
    Serial.println("Settings saved to persistent storage");
}

void rainbow(CRGB* leds, uint8_t numLeds) {
    fill_rainbow(leds, numLeds, gHue, 7);
}

void confetti(CRGB* leds, uint8_t numLeds) {
    fadeToBlackBy(leds, numLeds, 10);
    uint8_t pos = random16(numLeds);
    leds[pos] += CHSV(gHue + random8(64), 200, 255);
}

void sinelon(CRGB* leds, uint8_t numLeds) {
    fadeToBlackBy(leds, numLeds, 20);
    uint8_t pos = beatsin16(13, 0, numLeds - 1);
    leds[pos] += CHSV(gHue, 255, 192);
}

void bpm(CRGB* leds, uint8_t numLeds) {
    uint8_t BeatsPerMinute = 62;
    uint8_t beat = beatsin8(BeatsPerMinute, 64, 255);
    for (uint8_t i = 0; i < numLeds; i++) {
        leds[i] = ColorFromPalette(PartyColors_p, gHue + (i * 2), beat - gHue + (i * 10));
    }
}

void juggle(CRGB* leds, uint8_t numLeds) {
    fadeToBlackBy(leds, numLeds, 20);
    uint8_t dothue = 0;
    for (uint8_t i = 0; i < 8; i++) {
        leds[beatsin16(i + 7, 0, numLeds - 1)] |= CHSV(dothue, 200, 255);
        dothue += 32;
    }
}

void cylon(CRGB* leds, uint8_t numLeds) {
    static uint8_t pos = 0;
    static int8_t direction = 1;
    fadeToBlackBy(leds, numLeds, 20);
    pos += direction;
    if (pos == 0 || pos == numLeds - 1) direction *= -1;
    leds[pos] = CHSV(gHue, 255, 255);
}

void processButtonState(Button &button) {
    button.state = digitalRead(button.pin);
    if (button.isSwitch) {
        if (button.state != button.prevState) {
            delay(buttonDelay);
            processSwitch(button);
        }
    } else {
        if (button.state == LOW && button.prevState == HIGH) {
            delay(buttonDelay);
            Serial.println("Button 0 clicked");
            processButton(button);
        }
    }

    button.prevState = digitalRead(button.pin);
}
//0 toggle 1 aniamtion 2 color
void processSwitch(Button &button) {
    switch(button.action) {
        case 0:
            if (button.state == LOW) {
                Serial.println("Button 0 clicked on");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        ledStrips[i].isOn = true;
                        Serial.println("Process switch case 1 fill solid");
                    }
                }
            } else {
                Serial.println("Button 0 clicked off");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        ledStrips[i].isOn = false;
                        Serial.println("Process switch case 1 fill black");
                    }
                }
            }
            break;

        case 1:
            if (button.state == LOW) {
                Serial.println("Button 0 clicked on animation");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        ledStrips[i].animation = button.animation;
                        // ledStrips[i].isOn = true;
                        Serial.println("Process switch case 2 fill solid");
                    }
                }
            } else {
                Serial.println("Button 0 clicked off animation");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        ledStrips[i].animation = 0;
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        if (ledStrips[i].isOn == true) {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        }
                        // ledStrips[i].isOn = true;
                        Serial.println("Process switch case 2 fill solid");
                    }
                }
            }
            break;

        case 2:
            if (button.state == LOW) {
                Serial.println("Button 0 clicked on color");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( button.h,  button.s,  button.v));
                        // ledStrips[i].isOn = true;
                        Serial.println("Process switch case 3 fill solid");
                    }
                }
            } else {
                Serial.println("Button 0 clicked off color");
                for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                    if (button.ledIds[i] == true) {
                        if (ledStrips[i].isOn == true) {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                            fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        } else {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        }
                        // ledStrips[i].isOn = true;
                        Serial.println("Process switch case 3 fill solid");
                    }
                }
            }
            break;
    }
}

void processButton(Button &button) {
    // spradzamy czy wyłączyć czy włączyć
    bool switchOf = false;
    switch(button.action) {
        case 0:
            Serial.println("Process button case 1");
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.ledIds[i]) {
                    if (ledStrips[i].isOn) {
                        switchOf = true;
                        break;
                    }
                }
            }
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.ledIds[i] == true) {
                    if (switchOf) {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        ledStrips[i].isOn = false;
                        Serial.println("Process button case 1 fill black");
                    } else {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        ledStrips[i].isOn = true;
                        Serial.println("Process button case 1 fill solid");
                    }
                }
            }
            Serial.println("Process button case 1 finished");
            break;

        case 1:
            Serial.println("Process button case 2");
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.animation == ledStrips[i].animation) {
                    switchOf = true; // zle zmienic na licznik - jezeli wszystkie == to wtedy
                    break;
                }
            }
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.ledIds[i] == true) {
                    if (switchOf) {
                        ledStrips[i].animation = 0;
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        if (ledStrips[i].isOn == true) {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        }
                        Serial.println("Process button case 2 animation off");
                    } else {
                        ledStrips[i].animation = button.animation;
                        // ledStrips[i].isOn = true;
                        Serial.println("Process button case 2 animation on");
                    }
                }
            }
            Serial.println("Process button case 2 finished");
            break;

        case 2:
            Serial.println("Process button case 3");
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.ledIds[i]) {
                    if (ledStrips[i].isOn) {
                        switchOf = true;
                        break;
                    }
                }
            }
            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                if (button.ledIds[i] == true) {
                    if (switchOf) {
                        if (ledStrips[i].isOn == true) {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                            fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( ledStrips[i].h,  ledStrips[i].s,  ledStrips[i].v));
                        } else {
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        }
                        Serial.println("Process button case 3 color off");
                    } else {
                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV( button.h,  button.s,  button.v));
                        Serial.println("Process button case 3 color on");
                    }
                }
            }
            Serial.println("Process button case 3 finished");
            break;
    }
}