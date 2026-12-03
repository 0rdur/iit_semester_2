const int plusPins[3] = {13, 11, 9};
const int groundPins[3] = {12, 10, 8};

const unsigned long interval[3] = {500, 800, 1300};  // ms per LED
unsigned long lastChange[3] = {0, 0, 0};
bool state[3] = {false, false, false};

void setup() {
  for (int i = 0; i < 3; i++) {
    pinMode(plusPins[i], OUTPUT);
    pinMode(groundPins[i], OUTPUT);
    digitalWrite(groundPins[i], LOW);   // acts as GND
    digitalWrite(plusPins[i], LOW);
  }
}

void loop() {
  unsigned long now = millis();
  for (int i = 0; i < 3; i++) {
    if (now - lastChange[i] >= interval[i]) {
      lastChange[i] = now;
      state[i] = !state[i];
      digitalWrite(plusPins[i], state[i]);
    }
  }
}