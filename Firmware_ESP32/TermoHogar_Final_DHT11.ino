#include "BluetoothSerial.h"
#include <DHT.h>

#if !defined(CONFIG_BT_ENABLED) || !defined(CONFIG_BLUEDROID_ENABLED)
#error El Bluetooth no está habilitado en esta placa.
#endif
BluetoothSerial SerialBT;

// --- PINES ---
#define DHTPIN 13           // Conecta el pin de señal (DATA/S) del DHT11 a D13
#define DHTTYPE DHT11
#define PIN_RELE 26         // Tu relé ya conectado en D26

#define RELE_ON  LOW
#define RELE_OFF HIGH

DHT dht(DHTPIN, DHTTYPE);

unsigned long ultimaLectura = 0;
const unsigned long intervalo = 2000;

void setup() {
  Serial.begin(115200);
  SerialBT.begin("TermoHogar_ESP32");
  dht.begin();

  digitalWrite(PIN_RELE, RELE_OFF);
  pinMode(PIN_RELE, OUTPUT);

  Serial.println("TermoHogar listo: DHT11 real + Relé en D26.");
}

void loop() {
  // 1. CONTROL DEL RELÉ DESDE LA APP (ON / OFF)
  if (SerialBT.available()) {
    char comando = SerialBT.read();

    if (comando == '1') {
      digitalWrite(PIN_RELE, RELE_ON);
      Serial.println("Ventilación (Relé): ENCENDIDA");
    } else if (comando == '0') {
      digitalWrite(PIN_RELE, RELE_OFF);
      Serial.println("Ventilación (Relé): APAGADA");
    }
  }

  // 2. LECTURA REAL DEL DHT11 CADA 2 SEGUNDOS
  unsigned long tiempoActual = millis();
  if (tiempoActual - ultimaLectura >= intervalo) {
    ultimaLectura = tiempoActual;

    float temperatura = dht.readTemperature();
    float humedad = dht.readHumidity();

    if (isnan(temperatura) || isnan(humedad)) {
      Serial.println("Error al leer el DHT11. Revisa los cables.");
      return;
    }

    String mensaje = "Temp: " + String(temperatura, 1) + " C, Hum: " + String(humedad, 0) + " %";
    Serial.println(mensaje);
    SerialBT.println(mensaje);
  }
}
