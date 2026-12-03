void setup() {
  Serial.begin(9600);
}

void loop() {
  int value = analogRead(A0);
  Serial.print("Sensor value: ");
  Serial.println(value);
  delay(500);
}
