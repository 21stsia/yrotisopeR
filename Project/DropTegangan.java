import java.util.Scanner;

/*
 * Analisis Drop Tegangan Kabel pada Instalasi Penerangan Lorong Panjang
 * Nama : [Nama]
 * NIM  : [NIM]
 */
public class DropTegangan {

    // Konstanta
    static final double RHO_TEMBAGA = 0.0175; // hambatan jenis tembaga (ohm.mm2/m)
    static final double BATAS_DROP = 5.0;     // batas drop tegangan (%)

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan;

        // Menu diulang sampai pengguna memilih 4
        do {
            tampilkanMenu();
            pilihan = bacaPilihan();

            switch (pilihan) {
                case 1:
                    menuHambatan();
                    break;
                case 2:
                    menuDropTegangan();
                    break;
                case 3:
                    menuPanjangMaksimum();
                    break;
                case 4:
                    System.out.println("Program selesai. Terima kasih.");
                    break;
                default:
                    System.out.println("ERROR: Pilihan menu hanya 1 sampai 4.");
            }

            if (pilihan != 4) {
                System.out.print("\nTekan Enter untuk kembali ke menu utama...");
                bacaBaris();
            }
        } while (pilihan != 4);
    }

    static void tampilkanMenu() {
        System.out.println("\n==============================================");
        System.out.println(" ANALISIS DROP TEGANGAN KABEL LORONG PANJANG");
        System.out.println("==============================================");
        System.out.println("1. Hitung hambatan kabel");
        System.out.println("2. Analisis drop tegangan");
        System.out.println("3. Hitung panjang kabel maksimum");
        System.out.println("4. Keluar");
        System.out.print("Pilih menu: ");
    }

    // Membaca satu baris dari keyboard; berhenti jika input sudah habis
    static String bacaBaris() {
        if (!input.hasNextLine()) {
            System.out.println("\nInput berakhir. Program ditutup.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    // Mengembalikan nomor menu, atau -1 jika bukan bilangan bulat
    static int bacaPilihan() {
        try {
            return Integer.parseInt(bacaBaris());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Meminta angka sampai nilainya berada di antara min dan max
    static double bacaAngka(String pesan, double min, double max) {
        while (true) {
            System.out.print(pesan);
            try {
                // koma diubah menjadi titik, agar 1,5 sama dengan 1.5
                double nilai = Double.parseDouble(bacaBaris().replace(',', '.'));
                if (nilai >= min && nilai <= max) {
                    return nilai;
                }
                System.out.println("ERROR: Nilai harus antara " + min + " dan " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Input harus berupa angka.");
            }
        }
    }

    // R = rho x (2 x L) / A ; dikali 2 karena ada penghantar pergi dan pulang
    static double hitungHambatan(double panjang, double luas) {
        return RHO_TEMBAGA * 2 * panjang / luas;
    }

    static void menuHambatan() {
        System.out.println("\n--- Hitung Hambatan Kabel ---");
        double panjang = bacaAngka("Panjang kabel (m)         : ", 1, 5000);
        double luas = bacaAngka("Luas penampang (mm2)      : ", 0.5, 300);

        double hambatan = hitungHambatan(panjang, luas);
        System.out.printf("Hambatan kabel            : %.5f ohm%n", hambatan);
    }

    static void menuDropTegangan() {
        System.out.println("\n--- Analisis Drop Tegangan ---");
        double tegangan = bacaAngka("Tegangan sumber (V)       : ", 1, 1000);
        double daya = bacaAngka("Total daya lampu (W)      : ", 1, 100000);
        double panjang = bacaAngka("Panjang kabel (m)         : ", 1, 5000);
        double luas = bacaAngka("Luas penampang (mm2)      : ", 0.5, 300);

        double hambatan = hitungHambatan(panjang, luas);
        double arus = daya / tegangan;          // I = P / V
        double drop = arus * hambatan;          // dV = I x R
        double persen = drop / tegangan * 100;

        System.out.println("\nHasil:");
        System.out.printf("Hambatan kabel  : %.5f ohm%n", hambatan);
        System.out.printf("Arus beban      : %.3f A%n", arus);
        System.out.printf("Drop tegangan   : %.3f V%n", drop);
        System.out.printf("Persentase drop : %.2f %%%n", persen);

        // Jika drop >= tegangan sumber, model perhitungan sudah tidak berlaku
        if (drop >= tegangan) {
            System.out.println("Status          : TIDAK LAYAK (data di luar jangkauan model)");
        } else {
            System.out.printf("Tegangan ujung  : %.3f V%n", tegangan - drop);
            if (persen <= BATAS_DROP) {
                System.out.println("Status          : LAYAK");
            } else {
                System.out.println("Status          : TIDAK LAYAK, perbesar penampang kabel");
            }
        }
    }

    static void menuPanjangMaksimum() {
        System.out.println("\n--- Hitung Panjang Kabel Maksimum ---");
        double tegangan = bacaAngka("Tegangan sumber (V)       : ", 1, 1000);
        double daya = bacaAngka("Total daya lampu (W)      : ", 1, 100000);
        double luas = bacaAngka("Luas penampang (mm2)      : ", 0.5, 300);

        double arus = daya / tegangan;
        double dropIzin = BATAS_DROP / 100 * tegangan;
        double panjangMaks = dropIzin * luas / (2 * RHO_TEMBAGA * arus);

        System.out.printf("Arus beban                : %.3f A%n", arus);
        System.out.printf("Drop tegangan diizinkan   : %.3f V%n", dropIzin);
        System.out.printf("Panjang kabel maksimum    : %.2f m%n", panjangMaks);
    }
}
