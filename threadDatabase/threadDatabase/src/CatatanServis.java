public class CatatanServis {
    private int id;
    private String platNomor;
    private String jenisServis;
    private int kilometer;

    public CatatanServis(int id, String platNomor, String jenisServis, int kilometer) {
        this.id = id;
        this.platNomor = platNomor;
        this.jenisServis = jenisServis;
        this.kilometer = kilometer;
    }

    public int getId() {
        return id;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public String getJenisServis() {
        return jenisServis;
    }

    public int getKilometer() {
        return kilometer;
    }
}