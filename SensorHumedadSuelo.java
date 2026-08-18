import java.util.concurrent.ThreadLocalRandom;

public class SensorHumedadSuelo extends Sensor {
    private double humedadPct;

    public SensorHumedadSuelo(String id, String ubicacion, boolean activo) {
        super(id, ubicacion, activo);
    }

    @Override
    public double tomarLectura() {
        if (!isActivo()) {
            return 0.0;
        }
        this.humedadPct = ThreadLocalRandom.current().nextDouble(0.0, 100.0);
        return Math.round(this.humedadPct * 100.0) / 100.0;
    }

    public double getHumedadPct() {
        return humedadPct;
    }
}