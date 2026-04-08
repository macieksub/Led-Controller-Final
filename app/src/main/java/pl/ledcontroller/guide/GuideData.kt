package pl.ledcontroller.guide

import pl.ledcontroller.R

object GuideData {
    val hardwareSteps = listOf(
        GuideStep(
            imageRes = R.drawable.hardwarestep1,
            description = "Required Components:\n" +
                    "• ESP32 Board\n" +
                    "• Addressable LED Strip\n" +
                    "• Appropriate Power Supply\n" +
                    "• 300-500Ω Resistor\n" +
                    "• 1000µF Capacitor\n" +
                    "• Wires"
            /*
            AI Image Prompt:
            Create technical electronics layout diagram. Reference actual electronics:
            - NodeMCU ESP32 development board (30% of image width, centered)
            - 1-meter WS2812B LED strip segment with visible LEDs and 3-pin connectors
            - Standard 5V/12V DC power supply brick with barrel connector
            - Through-hole 330Ω resistor with brown-black-brown-gold bands
            - 1000µF electrolytic capacitor with polarity stripe
            - Colorful Dupont jumper wires (male-to-female)

            Style requirements:
            - Pure white background (#FFFFFF)
            - High contrast black outlines (2px width)
            - Component labels in technical Arial font
            - Top-down 2D view like engineering drawing
            - Electronic schematic symbols next to real components
            - Size reference ruler at bottom
            */
        ),
        GuideStep(
            imageRes = R.drawable.hardwarestep2,
            description = "ESP32 Power Connection:\n" +
                    "• Connect USB cable to ESP32 for programming\n" +
                    "• Or connect dedicated 5V power supply to VIN\n" +
                    "• Important: ESP32 always needs 5V, never more!"
            /*
            AI Image Prompt:
            Create technical power connection diagram on white background. Show:
            - ESP32 DevKit board with detailed pin layout
            - Micro USB port on left side
            - VIN pin highlighted in red
            - GND pins marked in black
            - Two power options shown with arrows:
              1. USB power path (blue)
              2. 5V to VIN (red)
            - Add voltage labels and "5V ONLY!" warning
            - Include pin numbers and polarity
            - Use standard electrical symbols
            - Show actual connection points
            */
        ),
        GuideStep(
            imageRes = R.drawable.hardwarestep3,
            description = "Power Supply Setup:\n" +
                    "• Choose correct power supply (5V or 12V)\n" +
                    "• Connect 1000µF capacitor to power supply\n" +
                    "• Calculate total power: LEDs × 60mA"
            /*
            AI Image Prompt:
            Create power supply technical diagram showing:
            - Left side: 5V power setup
              * Power brick with barrel connector
              * 1000µF capacitor connection
              * Voltage markings
            - Right side: 12V power setup
              * DC supply with screw terminals
              * Capacitor placement
              * Voltage indicators
            - Add power calculations
            - Show polarity markers
            - Include safety warnings
            - Use schematic symbols
            */
        ),
        GuideStep(
            imageRes = R.drawable.hardwarestep4,
            description = "Ground Connections:\n" +
                    "• Connect all GND points together:\n" +
                    "• ESP32 GND\n" +
                    "• LED strip GND\n" +
                    "• Power supply GND"
            /*
            AI Image Prompt:
            Create ground wiring diagram with:
            - Three main components in triangle layout:
              * ESP32 board (top)
              * LED strip (right)
              * Power supply (left)
            - All ground connections in black
            - Standard ground symbols
            - Connection points clearly marked
            - Wire paths optimized
            - Add GND labels
            - Show proper grounding technique
            - Include testing points
            */
        ),

        GuideStep(
            imageRes = R.drawable.hardwarestep5,
            description = "LED Strip Power:\n" +
                    "• Connect LED strip VDD to power supply positive\n" +
                    "• Double check voltage matches LED strip type\n" +
                    "• Ensure proper current capacity"
            /*
            AI Image Prompt:
            Create LED power connection diagram showing:
            - LED strip with visible 3-pin connectors
            - Power supply output terminals
            - Main power lines:
              * Red wire for VDD/positive
              * Black wire for ground
            - Voltage level indicators (5V/12V)
            - Current capacity markings
            - Power injection points
            - Direction of power flow
            - Add polarity markers
            - Show proper wire gauge
            - Include voltage check points
            */
        ),
        GuideStep(
            imageRes = R.drawable.hardwarestep6,
            description = "Data Connection:\n" +
                    "• Connect 330Ω resistor to ESP32 GPIO pin\n" +
                    "• Connect other end to LED strip DIN\n" +
                    "• Check LED strip direction arrow"
            /*
            AI Image Prompt:
            Create data signal path diagram showing:
            - ESP32 GPIO pin clearly marked
            - 330Ω resistor placement with color bands
            - LED strip DIN input connection
            - Signal flow direction arrow
            - Logic level marks (3.3V)
            - Data path in blue color
            - Connection sequence
            - Pin numbers labeled
            - Add timing notes
            - Show proper wire routing
            */
        ),
        GuideStep(
            imageRes = R.drawable.hardwarestep7,
            description = "Final Testing:\n" +
                    "1. Power up ESP32 first\n" +
                    "2. Verify voltage levels\n" +
                    "3. Connect LED power\n" +
                    "4. Test with low brightness"
            /*
            AI Image Prompt:
            Create technical testing procedure diagram with:
            - Four sequential steps:
            1. ESP32 power verification
            2. Voltage measurement points
            3. LED strip power connection
            4. Initial LED testing
            - Add multimeter connection points
            - Show correct probe placement
            - Include voltage readings
            - Mark test sequence order
            - Add safety checkpoints
            - Show proper testing method
            */
        )
    )
    val hardwareStepsMax = hardwareSteps.size

    val softwareSteps = listOf(
        GuideStep(
            imageRes = R.drawable.softwarestep1,
            description = "1.1 Download Arduino IDE:\n" +
                    "• Go to arduino.cc/en/software\n" +
                    "• Download Arduino IDE for your OS\n" +
                    "• Run installer and follow setup wizard"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Stronę arduino.cc/en/software
            - Przyciski pobierania dla różnych systemów
            - Zaznaczony odpowiedni przycisk do pobrania
            - Widoczna wersja Arduino IDE (2.x)
            */
        ),
        GuideStep(
            imageRes = R.drawable.softwarestep2,
            description = "1.2 Install CP210x Driver:\n" +
                    "silabs.com/developer-tools/usb-to-uart-bridge-vcp-drivers?tab=downloads\n" +
                    "• Download CP210x driver for your OS\n" +
                    "• Install driver for your OS\n" +
                    "• Restart computer if required"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Stronę Silicon Labs z driverami CP210x
            - Zaznaczony link do pobrania
            - Okno instalatora drivera
            - Komunikat o pomyślnej instalacji
            */
        ),
        GuideStep(
            imageRes = R.drawable.softwarestep3,
            description = "1.3 Add ESP32 to Arduino IDE:\n" +
                    "• Open Arduino IDE\n" +
                    "• Go to File → Preferences"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Okno Preferences w Arduino IDE
            - Pole "Additional Boards Manager URLs"
            - Wklejony link do ESP32
            - Przycisk OK zaznaczony
            */
        ),
        GuideStep(
            imageRes = R.drawable.softwarestep4,
            description = "• Add URL:\n" +
                    "https://raw.githubusercontent.com/espressif/arduino-esp32/gh-pages/package_esp32_index.json\n" +
                    "• Click OK"
        ),
        GuideStep(
            imageRes = R.drawable.softwarestep5,
            description = "1.4 Install ESP32 Board:\n" +
                    "• Tools → Board → Boards Manager"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Okno Boards Manager
            - Wyszukiwanie "ESP32"
            - Znaleziony pakiet ESP32
            - Przycisk Install i pasek postępu
            */
        ),
        GuideStep(
            imageRes = R.drawable.softwarestep6,
            description ="• Search for 'ESP32'\n" +
                    "• Install 'ESP32 by Espressif Systems'\n" +
                    "• Wait for installation to complete"
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "2.1 Select ESP32 Board:\n" +
                    "• Tools → Board → ESP32\n" +
                    "• Select 'ESP32 Dev Module'\n" +
                    "• Set Upload Speed to 115200"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Menu Tools w Arduino IDE
            - Rozwinięte podmenu Board
            - Zaznaczony ESP32 Dev Module
            - Ustawiona prędkość 115200
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "2.2 Select COM Port:\n" +
                    "• Connect ESP32 via USB\n" +
                    "• Tools → Port\n" +
                    "• Select new COM port\n" +
                    "• Note: COM number may vary"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Menu Tools → Port
            - Lista dostępnych portów COM
            - Zaznaczony nowy port ESP32
            - Menadżer urządzeń Windows z widocznym COM portem
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "3.1 Configure LED App:\n" +
                    "• Open LED Controller app\n" +
                    "• Enter LED strip length\n" +
                    "• Select LED type (WS2812B)\n" +
                    "• Choose data pin (default: 2)"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Ekran konfiguracji aplikacji
            - Pole wyboru długości LED
            - Wybór typu LED
            - Ustawienia pinu danych
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "3.2 Create Animation:\n" +
                    "• Select animation type\n" +
                    "• Adjust colors and speed\n" +
                    "• Preview animation\n" +
                    "• Save settings"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Ekran edycji animacji
            - Panel wyboru kolorów
            - Suwak prędkości
            - Przycisk podglądu
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "3.3 Generate Code:\n" +
                    "• Click 'Generate Code'\n" +
                    "• Review generated code\n" +
                    "• Copy code or share directly"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Przycisk generowania kodu
            - Wygenerowany kod Arduino
            - Opcje udostępniania
            - Przycisk kopiowania
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "4.1 Install FastLED:\n" +
                    "• Tools → Manage Libraries\n" +
                    "• Search for 'FastLED'\n" +
                    "• Click Install\n" +
                    "• Accept dependencies"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Library Manager
            - Wyszukiwanie "FastLED"
            - Przycisk instalacji
            - Okno zależności bibliotek
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "5.1 Paste and Verify Code:\n" +
                    "• Open new sketch in Arduino IDE\n" +
                    "• Paste generated code\n" +
                    "• Click Verify button (✓)"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Nowy sketch w Arduino IDE
            - Wklejony kod
            - Przycisk weryfikacji
            - Komunikat o powodzeniu kompilacji
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "5.2 Upload Code:\n" +
                    "• Click Upload button (→)\n" +
                    "• Watch upload progress\n" +
                    "• Hold BOOT if needed\n" +
                    "• Check success message"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Przycisk uploadu
            - Pasek postępu
            - Logi podczas wgrywania
            - Komunikat o zakończeniu
            */
        ),
        GuideStep(
            imageRes = R.drawable.no_image_placeholder,
            description = "6.1 Monitor Serial Output:\n" +
                    "• Tools → Serial Monitor\n" +
                    "• Set baud rate to 115200\n" +
                    "• Check for startup messages\n" +
                    "• Verify no error messages"
            /*
            Opis grafiki:
            Screenshot pokazujący:
            - Serial Monitor
            - Ustawienie 115200 baud
            - Komunikaty startowe
            - Brak błędów w logach
            */
        )
    )
    val softwareStepsMax = softwareSteps.size
}