import java.util.concurrent.ThreadLocalRandom;

public class SensorTemperatura extends Sensor {
    private double celsius;

    public SensorTemperatura(String id, String ubicacion, boolean activo) {
        super(id, ubicacion, activo);
    }

    @Override
    public double tomarLectura() {
        if (!isActivo()) {
            return 0.0;
        }
        this.celsius = ThreadLocalRandom.current().nextDouble(15.0, 45.0);
        return Math.round(this.celsius * 100.0) / 100.0;
    }

    public double getCelsius() {
        return celsius;
    }
}