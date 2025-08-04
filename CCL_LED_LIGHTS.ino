#include <SoftwareSerial.h>
#include <FastLED.h>

#define RX_PIN 10
#define TX_PIN 11
#define LED_PIN 6
#define NUM_LEDS 144

#define SOUND_SENSOR_PIN A0

SoftwareSerial bluetoothSerial(RX_PIN, TX_PIN);

CRGB leds[NUM_LEDS];

int lastRed = 0;
int lastGreen = 0;
int lastBlue = 0;
bool ledIsOn = false;
int currentBrightness = 0;
float smoothingFactor = 0.1;
int soundThreshold = 50;
int prevSoundLevel = 0;
bool beatDetected = false;
const float gamma = 2.2;

uint8_t gammaCorrect(uint8_t value) {
  return (uint8_t)(pow((float)value / 255.0, gamma) * 255.0 + 0.5);
}

void setup() {
  Serial.begin(9600);
  bluetoothSerial.begin(9600);

  FastLED.addLeds<WS2812B, LED_PIN, GRB>(leds, NUM_LEDS);

  fill_solid(leds, NUM_LEDS, CRGB::Black);
  FastLED.show();
}

void loop() {
  if (bluetoothSerial.available() > 0) {
    String data = bluetoothSerial.readStringUntil('\n');
    Serial.print("Received data: ");
    Serial.println(data);

    if (data == "on") {
      fill_solid(leds, NUM_LEDS, CRGB(lastRed, lastGreen, lastBlue));  // bolo feri
      FastLED.show();
      Serial.println("LED turned ON");
      ledIsOn = true;
    } else if (data == "off") {
      fill_solid(leds, NUM_LEDS, CRGB::Black);
      FastLED.show();
      Serial.println("LED turned OFF");
      ledIsOn = false;
    } else {

      int commaIndex1 = data.indexOf(',');
      int commaIndex2 = data.indexOf(',', commaIndex1 + 1);

      if (commaIndex1 != -1 && commaIndex2 != -1) {
        lastRed = data.substring(0, commaIndex1).toInt();
        lastGreen = data.substring(commaIndex1 + 1, commaIndex2).toInt();
        lastBlue = data.substring(commaIndex2 + 1).toInt();


        lastRed = gammaCorrect(lastRed);
        lastGreen = gammaCorrect(lastGreen);
        lastBlue = gammaCorrect(lastBlue);


        fill_solid(leds, NUM_LEDS, CRGB(lastRed, lastGreen, lastBlue));

        Serial.print("Setting LEDs to RGB values: ");
        Serial.print("Red: ");
        Serial.print(lastRed);
        Serial.print(", Green: ");
        Serial.print(lastGreen);
        Serial.print(", Blue: ");
        Serial.println(lastBlue);


        FastLED.show();
      }
    }
  }


  if (ledIsOn) {
    int soundLevel = analogRead(SOUND_SENSOR_PIN);
    Serial.print("Sound level: ");
    Serial.println(soundLevel);  // Debug yoveli shemtxvevistvis (lowkey useful agmochnda)


    if (soundLevel - prevSoundLevel > 50) {
      beatDetected = true;
    } else {
      beatDetected = false;
    }

    if (soundLevel > soundThreshold) {
      int newBrightness = map(soundLevel, 0, 1023, 0, 255);

      currentBrightness = (int)(currentBrightness * (1.0 - smoothingFactor) + newBrightness * smoothingFactor);


      if (beatDetected) {

        lastRed = random(0, 256);
        lastGreen = random(0, 256);
        lastBlue = random(0, 256);


        lastRed = gammaCorrect(lastRed);
        lastGreen = gammaCorrect(lastGreen);
        lastBlue = gammaCorrect(lastBlue);
      }

      fill_solid(leds, NUM_LEDS, CRGB(lastRed, lastGreen, lastBlue).nscale8(currentBrightness));
      FastLED.show();
    } else {
      fill_solid(leds, NUM_LEDS, CRGB(lastRed, lastGreen, lastBlue));
      FastLED.show();
    }

    prevSoundLevel = soundLevel;
  }
}