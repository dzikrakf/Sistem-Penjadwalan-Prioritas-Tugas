import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;

public class PrioTugasJadwal {
    static class Tugas {
        int id;
        String nama;
        String matkul;
        String jenis;
        LocalDateTime deadline;
        int bobot;
        int durasi;
        String tempat;
        double skor;

        Tugas(int id, String nama, String matkul, String jenis,
              LocalDateTime deadline, int bobot, int durasi, String tempat) {
            this.id = id;
            this.nama = nama;
            this.matkul = matkul;
            this.jenis = jenis;
            this.deadline = deadline;
            this.bobot = bobot;
            this.durasi = durasi;
            this.tempat = tempat;
        }
    }

    static class Jadwal {
        int id;
        String hari;       
        int slotMulai;     
        int slotSelesai;   
        String namaKelas;

        Jadwal(int id, String hari, int slotMulai, int slotSelesai, String namaKelas) {
            this.id = id;
            this.hari = hari;
            this.slotMulai = slotMulai;
            this.slotSelesai = slotSelesai;
            this.namaKelas = namaKelas;
        }
    }

    static class TimeSlot {
        int id; 
        String hari;
        int nomorSlot; 
        boolean isBusy;
        String keterangan;

        TimeSlot(int id, String hari, int nomorSlot) {
            this.id = id;
            this.hari = hari;
            this.nomorSlot = nomorSlot;
            this.isBusy = false;
            this.keterangan = "";
        }
    }

    static final Scanner in = new Scanner(System.in);
    static final ArrayList<Tugas> daftar = new ArrayList<>();
    static final Map<String, Integer> dataJenis = new LinkedHashMap<>();
    
    static final ArrayList<Jadwal> daftarJadwal = new ArrayList<>();
    static final ArrayList<TimeSlot> nodes = new ArrayList<>();
    static final ArrayList<ArrayList<Integer>> adjList = new ArrayList<>();

    static final String[] namaHari = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    static final String[] jenisTugas = {
            "Quiz", "Tugas Teori", "Presentasi", "Persiapan UTS",
            "Persiapan UAS", "Praktikum", "Responsi", "Tugas Coding", 
            "Laporan Praktikum", "Makalah / Artikel", "Project / Tugas Besar"
    };

    static final int[] lamaTugas = { 1, 2, 4, 6, 6, 6, 18, 18, 24, 24, 30 };

    static final DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd-MM-uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    static final String namaFile = "tugas.csv";
    static final String fileJadwal = "jadwal.csv"; 
    static int idBaru = 1;
    static int idJadwalBaru = 1; 

    // Variabel constant untuk menyamakan panjang garis (50 Karakter)
    static final String GARIS = "--------------------------------------------------";

    public static void main(String[] args) {
        isiJenis();
        inisialisasiGraph(); 
        bacaData();
        bacaDataJadwal();    

        while (true) {
            int pilih = menu();

            if (pilih == 1) { lihat(); jeda(); }
            else if (pilih == 2) { prioritas(); jeda(); }
            else if (pilih == 3) { rekomendasiTabel(); jeda(); }
            else if (pilih == 4) { kelolaTugas(); }
            else if (pilih == 5) { kelolaJadwalReguler(); }
            else {
                simpanData();
                simpanDataJadwal(); 
                clearScreen();
                System.out.println("Program selesai. Semua data berhasil disimpan!");
                break;
            }
        }
    }

    static void isiJenis() {
        for (int i = 0; i < jenisTugas.length; i++) {
            dataJenis.put(jenisTugas[i], lamaTugas[i]);
        }
    }

    // === MENU UTAMA ===
    static int menu() {
        while (true) {
            judul("MENU UTAMA");
            System.out.println("1. Tampilkan semua tugas");
            System.out.println("2. Tampilkan prioritas pengerjaan tugas");
            System.out.println("3. Tampilkan rekomendasi jadwal minggu ini");
            System.out.println("4. Kelola tugas");
            System.out.println("5. Kelola jadwal reguler");
            System.out.println("6. Keluar");
            System.out.println(GARIS);

            int pilih = inputAngka("Pilih menu: ");
            if (pilih >= 1 && pilih <= 6) return pilih;
            pesan("Pilihan harus angka 1 sampai 6.");
        }
    }

    // === SUBMENU OPSI 4: KELOLA TUGAS ===
    static void kelolaTugas() {
        while (true) {
            judul("KELOLA TUGAS");
            System.out.println("1. Tambah tugas");
            System.out.println("2. Edit tugas");
            System.out.println("3. Hapus tugas");
            System.out.println("4. Lihat data jenis tugas");
            System.out.println("5. Keluar");
            System.out.println(GARIS);
            int pilih = inputRentang("Pilih opsi: ", 1, 5);

            if (pilih == 1) tambah();
            else if (pilih == 2) edit();
            else if (pilih == 3) hapus();
            else if (pilih == 4) { lihatJenis(); jeda(); }
            else break; 
        }
    }

    // === SUBMENU OPSI 5: KELOLA JADWAL REGULER ===
    static void kelolaJadwalReguler() {
        while (true) {
            judul("KELOLA JADWAL");
            System.out.println("1. Tambah jadwal");
            System.out.println("2. Edit perhari");
            System.out.println("3. Hapus jadwal");
            System.out.println("4. Keluar");
            System.out.println(GARIS);
            int pilih = inputRentang("Pilih opsi: ", 1, 4);

            if (pilih == 1) tambahJadwal();
            else if (pilih == 2) editJadwalPerHari();
            else if (pilih == 3) hapusJadwal();
            else break; 
        }
    }

    static String getTeksWaktuSlot(int nomorSlot) {
        String[] rentang = {
            "07:30-08:30", "08:30-09:30", "09:30-10:30", "10:30-11:30", "11:30-12:30",
            "12:30-13:30", "13:30-14:30", "14:30-15:30", "15:30-16:30", "16:30-17:30"
        };
        if (nomorSlot >= 1 && nomorSlot <= 10) return rentang[nomorSlot - 1];
        return "Waktu Invalid";
    }

    static void inisialisasiGraph() {
        int idCounter = 0;
        for (String hari : namaHari) {
            for (int slot = 1; slot <= 10; slot++) {
                nodes.add(new TimeSlot(idCounter++, hari, slot));
                adjList.add(new ArrayList<>());
            }
        }
        for (int i = 0; i < 60; i++) {
            adjList.get(i).add((i + 1) % 60);
        }
    }

    static int getHariIndex(String hari) {
        for (int i = 0; i < namaHari.length; i++) {
            if (namaHari[i].equalsIgnoreCase(hari)) return i;
        }
        return -1;
    }

    static void plotJadwalKeGraph() {
        for (TimeSlot slot : nodes) {
            slot.isBusy = false;
            slot.keterangan = "";
        }
        for (Jadwal j : daftarJadwal) {
            int hIdx = getHariIndex(j.hari);
            if (hIdx == -1) continue;

            for (int s = j.slotMulai; s <= j.slotSelesai; s++) {
                int nodeId = (hIdx * 10) + (s - 1);
                if (nodeId >= 0 && nodeId < 60) {
                    nodes.get(nodeId).isBusy = true;
                    nodes.get(nodeId).keterangan = "K:" + j.namaKelas; 
                }
            }
        }
    }

    static int hitungNodeMulaiSekarang(LocalDateTime sekarang) {
        int hariIdx = sekarang.getDayOfWeek().getValue() - 1; 
        int hour = sekarang.getHour();
        int minute = ThermalGetMinute(sekarang);
        int slotIdx = 0;

        if (hariIdx == 6) { 
            hariIdx = 0;
            slotIdx = 0;
        } else if (hour < 7 || (hour == 7 && minute < 30)) {
            slotIdx = 0; 
        } else if (hour >= 17) {
            hariIdx = (hariIdx + 1) % 6; 
            slotIdx = 0;
        } else {
            slotIdx = hour - 7; 
            if (slotIdx > 9) slotIdx = 9;
        }
        return (hariIdx * 10) + slotIdx;
    }

    private static int ThermalGetMinute(LocalDateTime ldt) {
        return ldt.getMinute();
    }

    // === OPSI 3: REKOMENDASI JADWAL ===
    static void rekomendasiTabel() {
        judul("REKOMENDASI JADWAL MINGGU INI");
        
        plotJadwalKeGraph();
        LocalDateTime sekarang = LocalDateTime.now();

        if (!daftar.isEmpty()) {
            hitungSkor(sekarang);
            ArrayList<Tugas> urut = new ArrayList<>(daftar);
            mergeSort(urut, 0, urut.size() - 1);

            int startNodeId = hitungNodeMulaiSekarang(sekarang);
            for (Tugas t : urut) {
                ArrayList<TimeSlot> slotTerpilih = new ArrayList<>();
                Queue<Integer> queue = new LinkedList<>();
                boolean[] visitedBFS = new boolean[60];

                queue.add(startNodeId);
                visitedBFS[startNodeId] = true;

                while (!queue.isEmpty() && slotTerpilih.size() < t.durasi) {
                    int curr = queue.poll();
                    TimeSlot slot = nodes.get(curr);

                    if (!slot.isBusy) {
                        slotTerpilih.add(slot);
                    }

                    for (int tetangga : adjList.get(curr)) {
                        if (!visitedBFS[tetangga]) {
                            visitedBFS[tetangga] = true;
                            queue.add(tetangga);
                        }
                    }
                }

                if (slotTerpilih.size() == t.durasi) {
                    for (TimeSlot slot : slotTerpilih) {
                        slot.isBusy = true;
                        slot.keterangan = "T:" + t.nama; 
                    }
                }
            }
        }

        // Pembatas tabel tetap khusus agar pas dengan struktur matriks data
        String pembatas = "+---------------+---------------+---------------+---------------+---------------+---------------+---------------+";
        System.out.println(pembatas);
        System.out.printf("| %-13s | %-13s | %-13s | %-13s | %-13s | %-13s | %-13s |%n", 
            "Slot / Waktu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu");
        System.out.println(pembatas);

        for (int slot = 1; slot <= 10; slot++) {
            String teksWaktu = getTeksWaktuSlot(slot);
            String cellSenin  = dapatkanIsiCell(0, slot);
            String cellSelasa = dapatkanIsiCell(1, slot);
            String cellRabu   = dapatkanIsiCell(2, slot);
            String cellKamis  = dapatkanIsiCell(3, slot);
            String cellJumat  = dapatkanIsiCell(4, slot);
            String cellSabtu  = dapatkanIsiCell(5, slot);

            System.out.printf("| %-13s | %-13s | %-13s | %-13s | %-13s | %-13s | %-13s |%n", 
                teksWaktu, cellSenin, cellSelasa, cellRabu, cellKamis, cellJumat, cellSabtu);
            System.out.println(pembatas);
        }
        System.out.println("\n* Keterangan: [K:...] = Kuliah Reguler | [T:...] = Slot Belajar/Tugas");
        System.out.println("* Slot kosong otomatis diberi tanda strip (-).");
    }

    static String dapatkanIsiCell(int hariIdx, int nomorSlot) {
        int nodeId = (hariIdx * 10) + (nomorSlot - 1);
        TimeSlot slot = nodes.get(nodeId);
        if (!slot.isBusy || slot.keterangan.isEmpty()) {
            return "-";
        }
        String teks = slot.keterangan;
        if (teks.length() > 13) {
            return teks.substring(0, 10) + "...";
        }
        return teks;
    }

    // === FITUR EDIT JADWAL PER HARI ===
    static void editJadwalPerHari() {
        judul("EDIT JADWAL PER HARI");
        System.out.println("Pilih Hari:");
        for (int i = 0; i < namaHari.length; i++) {
            System.out.println((i + 1) + ". " + namaHari[i]);
        }
        int hPilih = inputRentang("Pilih Hari (1-6): ", 1, 6);
        String hariTarget = namaHari[hPilih - 1];

        judul("JADWAL HARI " + hariTarget.toUpperCase());
        boolean adaJadwal = false;
        for (Jadwal j : daftarJadwal) {
            if (j.hari.equalsIgnoreCase(hariTarget)) {
                String rentangWaktu = "Slot " + j.slotMulai + "-" + j.slotSelesai;
                System.out.printf("ID %d -> %s [%s]%n", j.id, j.namaKelas, rentangWaktu);
                adaJadwal = true;
            }
        }

        if (!adaJadwal) {
            System.out.println("Tidak ada jadwal kuliah di hari " + hariTarget);
            jeda();
            return;
        }

        System.out.println(GARIS);
        int idEdit = inputAngka("Masukkan ID Jadwal (0 untuk batal): ");
        if (idEdit == 0) return;

        Jadwal target = null;
        for (Jadwal j : daftarJadwal) {
            if (j.id == idEdit && j.hari.equalsIgnoreCase(hariTarget)) {
                target = j;
                break;
            }
        }

        if (target == null) {
            pesan("ID Jadwal tidak ditemukan di hari tersebut.");
            return;
        }

        boolean subJalan = true;
        while (subJalan) {
            judul("EDIT DETAIL JADWAL (ID: " + target.id + ")");
            System.out.println("1. Nama Kelas/Matkul : " + target.namaKelas);
            System.out.println("2. Jam Masuk Kuliah  : Slot " + target.slotMulai);
            System.out.println("3. Jam Selesai Kuliah: Slot " + target.slotSelesai);
            System.out.println("4. Selesai & Simpan");
            System.out.println(GARIS);
            int editPilih = inputRentang("Pilih yang ingin diubah: ", 1, 4);

            if (editPilih == 1) {
                target.namaKelas = inputTeks("Nama baru: ");
            } else if (editPilih == 2) {
                target.slotMulai = inputRentang("Slot mulai baru (1-10): ", 1, 10);
                if (target.slotMulai > target.slotSelesai) target.slotSelesai = target.slotMulai;
            } else if (editPilih == 3) {
                target.slotSelesai = inputRentang("Slot selesai baru (" + target.slotMulai + "-10): ", target.slotMulai, 10);
            } else {
                subJalan = false;
            }
        }
        simpanDataJadwal();
        pesan("Jadwal kuliah berhasil diperbarui!");
    }

    static void tambahJadwal() {
        judul("TAMBAH JADWAL");
        System.out.println("Pilih Hari:");
        for (int i = 0; i < namaHari.length; i++) {
            System.out.println((i + 1) + ". " + namaHari[i]);
        }
        int hPilih = inputRentang("Pilih Hari (1-6): ", 1, 6);
        String hari = namaHari[hPilih - 1];

        System.out.println("\n--- INDEKS SLOT WAKTU ---");
        for (int i = 1; i <= 10; i++) {
            System.out.println("Slot " + i + " (" + getTeksWaktuSlot(i) + ")");
        }
        System.out.println(GARIS);
        
        int slotMulai = inputRentang("Masuk pada Slot ke (1-10)     : ", 1, 10);
        int slotSelesai = inputRentang("Selesai pada Slot ke (" + slotMulai + "-10)  : ", slotMulai, 10);
        String namaKelas = inputTeks("Nama Mata Kuliah / Kelas       : ");

        daftarJadwal.add(new Jadwal(idJadwalBaru++, hari, slotMulai, slotSelesai, namaKelas));
        simpanDataJadwal();
        pesan("Jadwal kuliah baru berhasil disimpan!");
    }

    static void hapusJadwal() {
        judul("HAPUS JADWAL");
        if (daftarJadwal.isEmpty()) {
            System.out.println("Tidak ada jadwal kuliah yang tersimpan.");
            jeda();
            return;
        }
        
        System.out.printf("%-4s %-8s %-12s %-20s%n", "ID", "Hari", "Slot", "Mata Kuliah");
        System.out.println(GARIS);
        for (Jadwal j : daftarJadwal) {
            String rentangWaktu = "Slot " + j.slotMulai + "-" + j.slotSelesai;
            System.out.printf("%-4d %-8s %-12s %-20s%n", j.id, j.hari, rentangWaktu, j.namaKelas);
        }
        System.out.println(GARIS);
        int id = inputAngka("Masukkan ID Jadwal (0 untuk batal): ");
        if (id == 0) return;

        Jadwal target = null;
        for (Jadwal j : daftarJadwal) {
            if (j.id == id) { target = j; break; }
        }

        if (target != null) {
            daftarJadwal.remove(target);
            simpanDataJadwal();
            pesan("Jadwal kuliah berhasil dihapus.");
        } else {
            pesan("ID Jadwal tidak ditemukan.");
        }
    }

    // === OPSI 2: PRIORITAS TUGAS ===
    static void prioritas() {
        judul("PRIORITAS TUGAS");
        if (daftar.isEmpty()) {
            System.out.println("Belum ada tugas yang tersimpan.");
            return;
        }

        LocalDateTime sekarang = LocalDateTime.now();
        hitungSkor(sekarang);

        ArrayList<Tugas> urut = new ArrayList<>(daftar);
        mergeSort(urut, 0, urut.size() - 1);

        System.out.println("Waktu sekarang: " + sekarang.format(format));
        System.out.println(GARIS);

        for (int i = 0; i < urut.size(); i++) {
            System.out.println("URUTAN KE- " + (i + 1));
            tampilTugas(urut.get(i), sekarang);
        }
    }

    static void tambah() {
        judul("TAMBAH TUGAS");
        String nama = inputTeks("Nama tugas         : ");
        String matkul = inputTeks("Mata kuliah        : ");
        String jenis = pilihJenis();
        LocalDateTime deadline = inputDeadline();
        int bobot = inputRentang("Bobot tugas (1-100): ", 1, 100);
        String tempat = inputTeks("Tempat pengumpulan : ");

        int durasi = dataJenis.get(jenis);
        daftar.add(new Tugas(idBaru++, nama, matkul, jenis, deadline, bobot, durasi, tempat));
        simpanData();
        pesan("Tugas baru berhasil ditambahkan!");
    }

    // === OPSI 1: DAFTAR TUGAS ===
    static void lihat() {
        judul("DAFTAR TUGAS");
        if (daftar.isEmpty()) {
            System.out.println("Belum ada tugas yang tersimpan.");
            return;
        }
        LocalDateTime sekarang = LocalDateTime.now();
        for (Tugas t : daftar) {
            tampilTugas(t, sekarang);
        }
    }

    static void edit() {
        if (daftar.isEmpty()) {
            judul("EDIT TUGAS");
            System.out.println("Belum ada tugas yang dapat diedit.");
            jeda();
            return;
        }

        Tugas t = pilihTugas("EDIT TUGAS");
        if (t == null) return;

        boolean jalan = true;
        boolean berubah = false;

        while (jalan) {
            judul("EDIT TUGAS");
            tampilSingkat(t);
            System.out.println(GARIS);
            System.out.println("1. Nama tugas");
            System.out.println("2. Mata kuliah");
            System.out.println("3. Jenis tugas");
            System.out.println("4. Deadline");
            System.out.println("5. Bobot tugas");
            System.out.println("6. Tempat pengumpulan");
            System.out.println("7. Selesai edit");
            System.out.println(GARIS);

            int pilih = inputRentang("Pilih bagian: ", 1, 7);

            if (pilih == 1) { t.nama = inputTeks("Nama tugas baru: "); berubah = true; }
            else if (pilih == 2) { t.matkul = inputTeks("Mata kuliah baru: "); berubah = true; }
            else if (pilih == 3) { t.jenis = pilihJenis(); t.durasi = dataJenis.get(t.jenis); berubah = true; }
            else if (pilih == 4) { t.deadline = inputDeadline(); berubah = true; }
            else if (pilih == 5) { t.bobot = inputRentang("Bobot baru (1-100): ", 1, 100); berubah = true; }
            else if (pilih == 6) { t.tempat = inputTeks("Tempat pengumpulan baru: "); berubah = true; }
            else { jalan = false; }
            
            if (jalan) pesan("Atribut data berhasil diperbarui.");
        }

        if (berubah) { simpanData(); pesan("Perubahan tugas berhasil disimpan!"); }
    }

    static void hapus() {
        if (daftar.isEmpty()) {
            judul("HAPUS TUGAS");
            System.out.println("Belum ada tugas yang dapat dihapus.");
            jeda();
            return;
        }

        Tugas t = pilihTugas("HAPUS TUGAS");
        if (t == null) return;

        judul("KONFIRMASI HAPUS");
        tampilSingkat(t);
        System.out.println(GARIS);

        if (inputYaTidak("Hapus tugas ini secara permanen? (y/n): ")) {
            daftar.remove(t);
            simpanData();
            pesan("Tugas berhasil dihapus.");
        }
    }

    static void lihatJenis() {
        judul("DATA JENIS TUGAS");
        System.out.printf("%-3s %-32s %-10s%n", "No", "Jenis Tugas", "Durasi");
        System.out.println(GARIS);
        for (int i = 0; i < jenisTugas.length; i++) {
            System.out.printf("%-3d %-32s %-10s%n", i + 1, jenisTugas[i], lamaTugas[i] + " slot");
        }
        System.out.println(GARIS);
    }

    static Tugas pilihTugas(String teksJudul) {
        while (true) {
            judul(teksJudul);
            for (Tugas t : daftar) {
                System.out.println("ID " + t.id + " - " + t.nama + " (" + t.matkul + ")");
            }
            System.out.println(GARIS);
            System.out.println("Masukkan 0 untuk batal.");
            int id = inputAngka("Pilih ID tugas: ");

            if (id == 0) return null;
            Tugas t = cari(id);
            if (t != null) return t;
            pesan("ID tidak valid.");
        }
    }

    static Tugas cari(int id) {
        for (Tugas t : daftar) {
            if (t.id == id) return t;
        }
        return null;
    }

    static String pilihJenis() {
        judul("PILIH JENIS TUGAS");
        for (int i = 0; i < jenisTugas.length; i++) {
            System.out.println((i + 1) + ". " + jenisTugas[i]);
        }
        System.out.println(GARIS);
        int pilih = inputRentang("Pilih jenis tugas: ", 1, jenisTugas.length);
        return jenisTugas[pilih - 1];
    }

    static LocalDateTime inputDeadline() {
        while (true) {
            judul("INPUT DEADLINE");
            System.out.println("Format penulisan: dd-MM-yyyy HH:mm");
            System.out.print("Masukkan Deadline: ");
            String teks = in.nextLine().trim();
            try {
                return LocalDateTime.parse(teks, format);
            } catch (DateTimeParseException e) {
                pesan("Format salah. Coba lagi.");
            }
        }
    }

    static String inputTeks(String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = in.nextLine().trim();
            if (!teks.isEmpty()) return teks.replace(",", ";");
            System.out.println("Tidak boleh kosong!");
        }
    }

    static int inputAngka(String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = in.nextLine().trim();
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException e) {
                System.out.println("Wajib diisi angka.");
            }
        }
    }

    static int inputRentang(String pesan, int min, int maks) {
        while (true) {
            int angka = inputAngka(pesan);
            if (angka >= min && angka <= maks) return angka;
            System.out.println("Pilihan berada di rentang " + min + " sampai " + maks + ".");
        }
    }

    static boolean inputYaTidak(String pesan) {
        while (true) {
            System.out.print(pesan);
            String jawab = in.nextLine().trim().toLowerCase();
            if (jawab.equals("y") || jawab.equals("ya")) return true;
            if (jawab.equals("n") || jawab.equals("tidak")) return false;
            System.out.println("Masukkan y atau n.");
        }
    }

    static void hitungSkor(LocalDateTime sekarang) {
        long min = Long.MAX_VALUE;
        long maks = Long.MIN_VALUE;

        for (Tugas t : daftar) {
            long sisa = Duration.between(sekarang, t.deadline).toMinutes();
            if (sisa < min) min = sisa;
            if (sisa > maks) maks = sisa;
        }

        for (Tugas t : daftar) {
            long sisa = Duration.between(sekarang, t.deadline).toMinutes();
            double nilaiDeadline = minMaxBalik(sisa, min, maks);
            double nilaiBobot = t.bobot / 100.0;
            double nilaiDurasi = minMax(t.durasi, 1, 30);

            t.skor = 0.50 * nilaiDeadline + 0.30 * nilaiBobot + 0.20 * nilaiDurasi;
        }
    }

    static double minMax(double nilai, double min, double maks) {
        if (min == maks) return 1.0;
        return (nilai - min) / (maks - min);
    }

    static double minMaxBalik(double nilai, double min, double maks) {
        if (min == maks) return 1.0;
        return (maks - nilai) / (maks - min);
    }

    static void mergeSort(ArrayList<Tugas> list, int kiri, int kanan) {
        if (kiri >= kanan) return;
        int tengah = (kiri + kanan) / 2;
        mergeSort(list, kiri, tengah);
        mergeSort(list, tengah + 1, kanan);
        gabung(list, kiri, tengah, kanan);
    }

    static void gabung(ArrayList<Tugas> list, int kiri, int tengah, int kanan) {
        ArrayList<Tugas> temp = new ArrayList<>();
        int i = kiri;
        int j = tengah + 1;

        while (i <= tengah && j <= kanan) {
            if (lebihDulu(list.get(i), list.get(j))) temp.add(list.get(i++));
            else temp.add(list.get(j++));
        }
        while (i <= tengah) temp.add(list.get(i++));
        while (j <= kanan) temp.add(list.get(j++));

        for (int k = 0; k < temp.size(); k++) {
            list.set(kiri + k, temp.get(k));
        }
    }

    static boolean lebihDulu(Tugas a, Tugas b) {
        if (a.skor != b.skor) return a.skor > b.skor;
        if (!a.deadline.equals(b.deadline)) return a.deadline.isBefore(b.deadline);
        return a.nama.compareToIgnoreCase(b.nama) <= 0;
    }

    static String sisaWaktu(LocalDateTime deadline, LocalDateTime sekarang) {
        long menit = Duration.between(sekarang, deadline).toMinutes();
        if (menit < 0) return "Lewat " + ubahMenit(Math.abs(menit));
        return ubahMenit(menit);
    }

    static String ubahMenit(long total) {
        long hari = total / 1440;
        long sisa = total % 1440;
        long jam = sisa / 60;
        long menit = sisa % 60;
        return hari + " hari " + jam + " jam " + menit + " menit";
    }

    // Tampilan Singkat khusus Menu Manajemen Internal (Edit/Hapus)
    static void tampilSingkat(Tugas t) {
        System.out.println("ID                 : " + t.id);
        System.out.println("Nama tugas         : " + t.nama);
        System.out.println("Mata kuliah        : " + t.matkul);
        System.out.println("Jenis tugas        : " + t.jenis);
        System.out.println("Deadline           : " + t.deadline.format(format));
        System.out.println("Bobot tugas        : " + t.bobot);
        System.out.println("Estimasi durasi    : " + t.durasi + " slot");
        System.out.println("Tempat pengumpulan : " + t.tempat);
    }

    // === TAMPILAN OUTPUT UTAMA (6 Informasi Inti) ===
    static void tampilTugas(Tugas t, LocalDateTime sekarang) {
        System.out.println("ID                 : " + t.id);
        System.out.println("Nama tugas         : " + t.nama);
        System.out.println("Mata kuliah        : " + t.matkul);
        System.out.println("Deadline           : " + t.deadline.format(format));
        System.out.println("Sisa waktu         : " + sisaWaktu(t.deadline, sekarang));
        System.out.println("Tempat pengumpulan : " + t.tempat);
        System.out.println(GARIS);
    }

    static void bacaData() {
        File file = new File(namaFile);
        if (!file.exists()) return;

        try (Scanner baca = new Scanner(file)) {
            int idMaks = 0;
            if (baca.hasNextLine()) baca.nextLine();

            while (baca.hasNextLine()) {
                String baris = baca.nextLine();
                if (baris.trim().isEmpty()) continue;
                String[] data = baris.split(",", -1);
                if (data.length != 8) continue;

                try {
                    int id = Integer.parseInt(data[0]);
                    String nama = data[1];
                    String matkul = data[2];
                    String jenis = data[3];
                    LocalDateTime deadline = LocalDateTime.parse(data[4], format);
                    int bobot = Integer.parseInt(data[5]);
                    int durasi = Integer.parseInt(data[6]);
                    String tempat = data[7];

                    daftar.add(new Tugas(id, nama, matkul, jenis, deadline, bobot, durasi, tempat));
                    if (id > idMaks) idMaks = id;
                } catch (Exception ignored) {}
            }
            idBaru = idMaks + 1;
        } catch (IOException e) {
            System.out.println("Gagal membaca database tugas.");
        }
    }

    static void simpanData() {
        try (PrintWriter tulis = new PrintWriter(namaFile)) {
            tulis.println("id,nama,matkul,jenis,deadline,bobot,durasi,tempat");
            for (Tugas t : daftar) {
                tulis.println(t.id + "," + t.nama + "," + t.matkul + "," + t.jenis + "," + t.deadline.format(format) + "," + t.bobot + "," + t.durasi + "," + t.tempat);
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan database tugas.");
        }
    }

    static void bacaDataJadwal() {
        File file = new File(fileJadwal);
        if (!file.exists()) return;

        try (Scanner baca = new Scanner(file)) {
            int idMaks = 0;
            if (baca.hasNextLine()) baca.nextLine();

            while (baca.hasNextLine()) {
                String baris = baca.nextLine();
                if (baris.trim().isEmpty()) continue;
                String[] data = baris.split(",", -1);
                if (data.length != 5) continue;

                try {
                    int id = Integer.parseInt(data[0]);
                    String hari = data[1];
                    int mulai = Integer.parseInt(data[2]);
                    int selesai = Integer.parseInt(data[3]);
                    String namaKelas = data[4];

                    daftarJadwal.add(new Jadwal(id, hari, mulai, selesai, namaKelas));
                    if (id > idMaks) idMaks = id;
                } catch (Exception ignored) {}
            }
            idJadwalBaru = idMaks + 1;
        } catch (IOException e) {
            System.out.println("Gagal memuat database jadwal reguler.");
        }
    }

    static void simpanDataJadwal() {
        try (PrintWriter tulis = new PrintWriter(fileJadwal)) {
            tulis.println("id,hari,jamMulai,jamSelesai,namaKelas");
            for (Jadwal j : daftarJadwal) {
                tulis.println(j.id + "," + j.hari + "," + j.slotMulai + "," + j.slotSelesai + "," + j.namaKelas);
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan database jadwal reguler.");
        }
    }

    static void judul(String teks) {
        clearScreen();
        System.out.println(teks);
        System.out.println(GARIS);
    }

    static void pesan(String teks) {
        clearScreen();
        System.out.println(teks);
        System.out.print("Tekan Enter untuk melanjutkan...");
        in.nextLine();
    }

    static void jeda() {
        System.out.print("\nTekan Enter untuk kembali...");
        in.nextLine();
        clearScreen();
    }

    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}