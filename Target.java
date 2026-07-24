public class Target {

    // [UAS] - Bukti Pemahaman
    // Entity ini merepresentasikan satu baris pada tabel bounty_list.
    // Field dibuat private agar tidak bisa diakses/diubah langsung dari
    // luar class -> ini penerapan Encapsulation. Akses hanya boleh lewat
    // getter dan setter di bawah.
    private int id;
    private String namaTarget;
    private int hargaBounty;

    // Constructor ini digunakan saat data DIBACA dari database (SELECT),
    // karena pada kondisi ini kolom id sudah pasti ada nilainya.
    public Target(int id, String namaTarget, int hargaBounty) {
        this.id = id;
        this.namaTarget = namaTarget;
        this.hargaBounty = hargaBounty;
    }

    // Constructor ini digunakan saat INSERT data baru dari GUI.
    // Kolom id tidak perlu diisi manual karena bersifat AUTO_INCREMENT
    // di MySQL, jadi nilainya akan digenerate otomatis oleh database.
    public Target(String namaTarget, int hargaBounty) {
        this.namaTarget = namaTarget;
        this.hargaBounty = hargaBounty;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaTarget() {
        return namaTarget;
    }

    public void setNamaTarget(String namaTarget) {
        this.namaTarget = namaTarget;
    }

    public int getHargaBounty() {
        return hargaBounty;
    }

    public void setHargaBounty(int hargaBounty) {
        this.hargaBounty = hargaBounty;
    }

    @Override
    public String toString() {
        return "Target{id=" + id +
                ", namaTarget='" + namaTarget + '\'' +
                ", hargaBounty=" + hargaBounty + '}';
    }
}
