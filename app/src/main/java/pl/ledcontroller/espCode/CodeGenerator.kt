package pl.ledcontroller.espCode

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedStrip

object CodeGenerator {

    fun generateBLEServerCode(
        ledStrips: List<LedStrip>,
        buttons: List<Button>,
        deviceName: String = "ESP32 LED Controller",
        serviceUUID: String = "6E400001-B5A3-F393-E0A9-E50E24DCCA9E",
        characteristicUUID: String = "6E400002-B5A3-F393-E0A9-E50E24DCCA9E",
        enableLogging: Boolean = false,
        advertisingDuration: Int = 120000
    ): String {
        val code = StringBuilder()

        // Nagłówek i biblioteki
        code.appendLine("""
            /*
             * Code generated automatically by Led Controller
             * Data: ${java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))}
             */
            
            #include <BLEDevice.h>
            #include <BLEServer.h>
            #include <BLEUtils.h>
            #include <FastLED.h>
            #include <Preferences.h>
            
            #define SERVICE_UUID           "${serviceUUID}"
            #define CHARACTERISTIC_UUID_RX "${characteristicUUID}"
            
            // Advertising settings
            #define ADVERTISING_DURATION ${advertisingDuration} // ${advertisingDuration/1000} minutes in milliseconds
            
            //Led
        """.trimIndent())

        // Definicje dla taśm LED
        for (strip in ledStrips) {
            code.appendLine("""
                #define LED_PIN_ID${strip.id} ${strip.dataPin}
                #define LED_NUM_ID${strip.id} ${strip.numberOfTotalLeds}
                #define LED_TYPE_ID${strip.id} ${strip.ledType}
                #define LED_ORDER_ID${strip.id} ${strip.ledOrder}
            """.trimIndent())
        }

        code.appendLine("\n#define STRIPS_NUMBER ${ledStrips.size}")

        // Sekcja przycisków
        code.appendLine("\n//Button\n#define BUTTONS_NUMBER ${buttons.size}")
        code.appendLine("uint8_t buttonDelay = 70;")

        // Deklaracje tablic LED
        for (strip in ledStrips) {
            code.appendLine("\nCRGB leds_ID${strip.id}[LED_NUM_ID${strip.id}];")
        }

        // Deklaracja funkcji do obsługi komend
        code.appendLine("\nvoid processCommand(uint8_t* data, size_t length);")

        // Struktury danych
        code.appendLine("""
            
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
        """.trimIndent())

        // Inicjalizacja tablic
        code.appendLine("\nLedStrip ledStrips[STRIPS_NUMBER] = {")
        for (i in ledStrips.indices) {
            val strip = ledStrips[i]
            val h = (strip.hsvColor.hue * 255).toInt()
            val s = (strip.hsvColor.saturation * 255).toInt()
            val v = (strip.hsvColor.value * 255).toInt()
            code.append("        {$h, $s, $v, ${if (strip.isOn) "true" else "false"}, leds_ID${strip.id}, LED_NUM_ID${strip.id}, ${strip.numberOfActiveLeds}, ${strip.animation.ordinal}}")
            if (i < ledStrips.size - 1) {
                code.appendLine(",")
            } else {
                code.appendLine("\n};")
            }
        }

        code.appendLine("\nButton buttons[BUTTONS_NUMBER] = {")
        for (i in buttons.indices) {
            val button = buttons[i]
            val h = (button.color.hue * 255).toInt()
            val s = (button.color.saturation * 255).toInt()
            val v = (button.color.value * 255).toInt()
            val isSwitch = when (button.type) {
                ButtonType.BUTTON -> "false"
                else -> "true" // SWITCH or OPTOISOLATOR
            }

            code.append("        {$h, $s, $v, $isSwitch, HIGH, HIGH, ${button.dataPin}, ${button.time}, ${button.action.ordinal}, ${button.animation.ordinal}, {")

            // Set which LED strips this button controls
            for (j in 0 until ledStrips.size) {
                code.append(if (button.ledIdList.contains(j)) "true" else "false")
                if (j < ledStrips.size - 1) {
                    code.append(", ")
                }
            }
            code.append("}}")

            if (i < buttons.size - 1) {
                code.appendLine(",")
            } else {
                code.appendLine("\n};")
            }
        }

        // Zmienne globalne BLE
        code.appendLine("""
            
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
                ${if (enableLogging) """Serial.println("BLE advertising stopped permanently");""" else ""}
            }
            
            // BLE server callbacks
            class MyServerCallbacks: public BLEServerCallbacks {
                void onConnect(BLEServer* pServer) {
                    deviceConnected = true;
                    ${if (enableLogging) """Serial.println("Device connected");""" else ""}
                };
            
                void onDisconnect(BLEServer* pServer) {
                    deviceConnected = false;
                    ${if (enableLogging) """Serial.println("Device disconnected");""" else ""}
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
                        ${if (enableLogging) """
                        Serial.print("Received Value: ");
                        for (uint8_t i = 0; i < length; i++) {
                            Serial.print(data[i], DEC);
                            Serial.print(" ");
                        }
                        Serial.println();
                        """ else ""}
            
                        // Process the command based on received byte array
                        processCommand(data, length);
                    }
                }
            };
        """.trimIndent())

        // Setup function
        code.appendLine("""
            
            void setup() {
        """.trimIndent())

        // Initialize LED strips
        for (strip in ledStrips) {
            code.appendLine("    FastLED.addLeds<LED_TYPE_ID${strip.id}, LED_PIN_ID${strip.id}, LED_ORDER_ID${strip.id}>(leds_ID${strip.id}, LED_NUM_ID${strip.id});")
        }

        for (strip in ledStrips) {
            code.appendLine("    fill_solid(leds_ID${strip.id}, LED_NUM_ID${strip.id}, CRGB::Black);")
        }

        code.appendLine("    FastLED.show();")

        // Initialize serial and other components
        code.appendLine("""
            
                // Initialize serial for debugging
                ${if (enableLogging) """Serial.begin(115200);
                Serial.println("Starting BLE LED Controller");""" else ""}
            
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
                BLEDevice::init("$deviceName");
            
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
                ${if (enableLogging) """Serial.println("BLE server is advertising for 2 minutes. After that, advertising will stop.");""" else ""}
            
                // Record the startup time
                startupTime = millis();
                advertisingStopped = false;
            
                // button
        """.trimIndent())

        // Initialize buttons
        for (i in buttons.indices) {
            code.appendLine("    pinMode(buttons[$i].pin, INPUT_PULLUP);")
        }

        code.appendLine("}")

        // Loop function
        code.appendLine("""
            
            void loop() {
                unsigned long currentMillis = millis();
            
                // Handle BLE connection events
                if (deviceConnected && !oldDeviceConnected) {
                    // Connected
                    oldDeviceConnected = deviceConnected;
                    ${if (enableLogging) """Serial.println("Connected to central device");""" else ""}
                }
            
                if (!deviceConnected && oldDeviceConnected) {
                    // Disconnected
                    oldDeviceConnected = deviceConnected;
                    ${if (enableLogging) """Serial.println("Disconnected from central device");""" else ""}
                    // Do not restart advertising after disconnect
                    delay(500); // Give the bluetooth stack the chance to get things ready
                    pServer->startAdvertising(); // Restart advertising
                    ${if (enableLogging) """Serial.println("Restarted advertising");""" else ""}
                }
            
                // Check if it's time to stop advertising (after defined duration from startup)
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
        """.trimIndent())

        // Dodajemy funkcję processCommand
        code.appendLine("""
            
            // Process received command from BLE
            void processCommand(uint8_t* data, size_t length) {
                // Check command format
                // if (length < 1) return;
            
                ${if (enableLogging) """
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
                """ else ""}
            
                uint8_t command = data[0];
            
                switch(command) {
                    case 1: // Control HSV - 6 bytes: [command, id, hue, saturation, value, activeLeds]
                        ledStrips[data[1]].h = data[2];
                        ledStrips[data[1]].s = data[3];
                        ledStrips[data[1]].v = data[4];
                        ledStrips[data[1]].isOn = true;
                        ledStrips[data[1]].animation = 0;
                        ledStrips[data[1]].numActiveLeds = data[5];
                        fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numTotalLeds, CRGB::Black);
                        fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numActiveLeds, CHSV(ledStrips[data[1]].h, ledStrips[data[1]].s, ledStrips[data[1]].v));
                        ${if (enableLogging) """
                        Serial.print("HSV updated - number of active leds ");
                        Serial.print(ledStrips[data[1]].numActiveLeds);
                        Serial.println(data[5]);
                        """ else ""}
                        break;
                    case 2: // Switch off - 2 bytes [command, id]
                        ledStrips[data[1]].isOn = false;
                        fill_solid(ledStrips[data[1]].leds, ledStrips[data[1]].numTotalLeds, CRGB::Black);
                        ${if (enableLogging) """
                        Serial.println("Switched Off");
                        Serial.println();
                        """ else ""}
                        break;
                    case 3: // Animation - 3 bytes [command, id, animation id]
                        // ledStrips[data[1]].isOn = true;
                        ledStrips[data[1]].animation = data[2];
                        ${if (enableLogging) """Serial.println("Animation");""" else ""}
                        break;
                    case 4: // All strips [command, hue, saturation, value]
                        for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            ledStrips[i].isOn = true;
                            ledStrips[i].animation = 0;
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CHSV(data[1], data[2], data[3]));
                            ${if (enableLogging) """Serial.println("Color all");""" else ""}
                        }
                        break;
                    case 5: // Switch off all - 1 byte [command]
                        for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            ledStrips[i].isOn = false;
                            fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                        }
                        ${if (enableLogging) """Serial.println("Switched Off all");""" else ""}
                        break;
                    case 6: // Animation - 2 bytes [command, animation id]
                        for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            // ledStrips[i].isOn = true;
                            ledStrips[i].animation = data[1];
                        }
                        ${if (enableLogging) """Serial.println("Animation");""" else ""}
                        break;
                    case 7: // Button - [command, id, hue, saturation, value, type, time, action, animation, [ledIdList]]
                        buttons[data[1]].h = data[2];
                        buttons[data[1]].s = data[3];
                        buttons[data[1]].v = data[4];
                        buttons[data[1]].isSwitch = data[5];
                        buttons[data[1]].time = data[6];
                        buttons[data[1]].action = data[7];
                        buttons[data[1]].animation = data[8];
                        for(uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            buttons[data[1]].ledIds[i] = false;
                        }
                        for(uint8_t i = 9; i < length; i++) {
                            buttons[data[1]].ledIds[data[i]] = true;
                        }
                        ${if (enableLogging) """Serial.println("Button updated");""" else ""}
                        saveButtons();
                        break;
                    default:
                        ${if (enableLogging) """Serial.println("Unknown command");""" else ""}
                        break;
                }
                saveLedStrips();
                ${if (enableLogging) """Serial.println("Settings saved to persistent storage");""" else ""}
            }
        """.trimIndent())

        // Animation functions
        code.appendLine("""
            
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
                        ${if (enableLogging) """Serial.println("Button clicked");""" else ""}
                        processButton(button);
                    }
                }
            
                button.prevState = digitalRead(button.pin);
            }
            
            //0 toggle 1 animation 2 color
            void processSwitch(Button &button) {
                switch(button.action) {
                    case 0: // TOGGLE
                        if (button.state == LOW) {
                            ${if (enableLogging) """Serial.println("Button clicked on");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    ledStrips[i].isOn = true;
                                    ${if (enableLogging) """Serial.println("Process switch TOGGLE fill solid");""" else ""}
                                }
                            }
                        } else {
                            ${if (enableLogging) """Serial.println("Button clicked off");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    ledStrips[i].isOn = false;
                                    ${if (enableLogging) """Serial.println("Process switch TOGGLE fill black");""" else ""}
                                }
                            }
                        }
                        break;
            
                    case 1: // ANIMATION
                        if (button.state == LOW) {
                            ${if (enableLogging) """Serial.println("Button clicked on animation");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    ledStrips[i].animation = button.animation;
                                    ${if (enableLogging) """Serial.println("Process switch ANIMATION set animation");""" else ""}
                                }
                            }
                        } else {
                            ${if (enableLogging) """Serial.println("Button clicked off animation");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    ledStrips[i].animation = 0;
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    if (ledStrips[i].isOn == true) {
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    }
                                    ${if (enableLogging) """Serial.println("Process switch ANIMATION restore solid");""" else ""}
                                }
                            }
                        }
                        break;
            
                    case 2: // COLOR
                        if (button.state == LOW) {
                            ${if (enableLogging) """Serial.println("Button clicked on color");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(button.h, button.s, button.v));
                                    ${if (enableLogging) """Serial.println("Process switch COLOR fill color");""" else ""}
                                }
                            }
                        } else {
                            ${if (enableLogging) """Serial.println("Button clicked off color");""" else ""}
                            for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                                if (button.ledIds[i] == true) {
                                    if (ledStrips[i].isOn == true) {
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    } else {
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    }
                                    ${if (enableLogging) """Serial.println("Process switch COLOR restore");""" else ""}
                                }
                            }
                        }
                        break;
                }
            }
            
            void processButton(Button &button) {
                // sprawdzamy czy wyłączyć czy włączyć
                bool switchOf = false;
                switch(button.action) {
                    case 0: // TOGGLE
                        ${if (enableLogging) """Serial.println("Process button TOGGLE");""" else ""}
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
                                    ${if (enableLogging) """Serial.println("Process button TOGGLE fill black");""" else ""}
                                } else {
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    ledStrips[i].isOn = true;
                                    ${if (enableLogging) """Serial.println("Process button TOGGLE fill solid");""" else ""}
                                }
                            }
                        }
                        ${if (enableLogging) """Serial.println("Process button TOGGLE finished");""" else ""}
                        break;
            
                    case 1: // ANIMATION
                        ${if (enableLogging) """Serial.println("Process button ANIMATION");""" else ""}
                        for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            if (button.ledIds[i]) {
                                if (ledStrips[i].animation == button.animation) {
                                    switchOf = true;
                                    break;
                                }
                            }
                        }
                        for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            if (button.ledIds[i] == true) {
                                if (switchOf) {
                                    ledStrips[i].animation = 0;
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    if (ledStrips[i].isOn == true) {
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    }
                                    ${if (enableLogging) """Serial.println("Process button ANIMATION off");""" else ""}
                                } else {
                                    ledStrips[i].animation = button.animation;
                                    ${if (enableLogging) """Serial.println("Process button ANIMATION on");""" else ""}
                                }
                            }
                        }
                        ${if (enableLogging) """Serial.println("Process button ANIMATION finished");""" else ""}
                        break;
            
                    case 2: // COLOR
                        ${if (enableLogging) """Serial.println("Process button COLOR");""" else ""}
                        for (uint8_t i = 0; i < STRIPS_NUMBER; i++) {
                            if (button.ledIds[i]) {
                                if (ledStrips[i].h == button.h && ledStrips[i].s == button.s && ledStrips[i].v == button.v) {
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
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(ledStrips[i].h, ledStrips[i].s, ledStrips[i].v));
                                    } else {
                                        fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    }
                                    ${if (enableLogging) """Serial.println("Process button COLOR restore");""" else ""}
                                } else {
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numTotalLeds, CRGB::Black);
                                    fill_solid(ledStrips[i].leds, ledStrips[i].numActiveLeds, CHSV(button.h, button.s, button.v));
                                    ledStrips[i].isOn = true;
                                    ${if (enableLogging) """Serial.println("Process button COLOR apply");""" else ""}
                                }
                            }
                        }
                        ${if (enableLogging) """Serial.println("Process button COLOR finished");""" else ""}
                        break;
                }
            }
        """.trimIndent())

        return code.toString()
    }


    fun saveCodeToFile(context: Context, code: String, deviceName: String = "ESP32 LED Controller"): Uri? {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "${deviceName.replace(" ", "_")}_$timestamp.ino"

            // Zapisz do plików wewnętrznych aplikacji
            val file = File(context.filesDir, fileName)
            FileOutputStream(file).use {
                it.write(code.toByteArray())
            }

            Toast.makeText(context, "Kod zapisany jako $fileName", Toast.LENGTH_SHORT).show()

            // Zwróć URI do pliku
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Błąd podczas zapisywania pliku: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }


    fun shareCodeAsText(context: Context, code: String) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_TEXT, code)
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Kod ESP32 LED Controller")

            // Uruchom intent do wyboru aplikacji
            context.startActivity(Intent.createChooser(shareIntent, "Udostępnij kod jako tekst"))

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Błąd podczas udostępniania: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    fun shareCodeAsFile(context: Context, code: String) {
        try {
            val fileUri = saveCodeToFile(context, code)
            if (fileUri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND)
                shareIntent.type = "application/octet-stream"
                shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri)
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Kod ESP32 LED Controller")

                // Uruchom intent do wyboru aplikacji
                context.startActivity(Intent.createChooser(shareIntent, "Udostępnij kod jako plik"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Błąd podczas udostępniania: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}