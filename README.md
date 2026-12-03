package org.example;

import javafx.animation.KeyFrame; // menentukan waktu
import javafx.animation.Timeline; // mengatur aksis yang dijalankan secara berulang
import javafx.geometry.Insets; // mengatur jarak
import javafx.geometry.Pos; // mengatur posisi
import javafx.scene.Scene; // menampung seluruh komponen app
import javafx.scene.control.*; // memanggil komponen GUI ky button, label, tectfield
import javafx.scene.layout.*; // memanggil praturan tata letak
import javafx.stage.Modality; // interaksi dengan jendela pop up dan jendela utama
import javafx.stage.Stage; // jendela apilkasi
import javafx.util.Duration; // menentukan durasi waktu

import java.text.NumberFormat; // mengatur format penulisan angka
import java.time.LocalDate; // untuk tanggal
import java.time.YearMonth; // bulan dan tahun
import java.util.*;
// class utama yang mengatur keseluruhan tampilan dan fungsi aplikasi WISHLOG
public class MainUI { //MASUKNYA MODUL 7 Object oriented programing ENCAPSULATION
    private final String PINK = "#FF84BA", BLUE = "#99C2FF", DARK_PINK = "#CA6180", BG = "#fff8fc", TEXT = "#49304F";
    private final List<WishlistItem> wishlist = new ArrayList<>();
    private final List<SavingsRecord> savingsHistory = new ArrayList<>(); // untuk menyimpan data wishlist, MODUL 6 "UDT (User Defined Type)"

    private double totalSavings = 0;
    private String page = "Beranda";
    private VBox content;
    private Label lWish, lSave, lAch, lQuote;
    private Button btnWishRef;
    private final Map<String, Button> menuButtons = new LinkedHashMap<>();
    private final String ACTIVE_MENU = "#C9B5E0";
    private final NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private Stage stage;

    // Untuk mengontrol bulan aktif pada kalender
    private YearMonth currentYearMonth = YearMonth.now();

    private final String[] quotes = {
            "Small steps every day, big dreams someday.",
            "Dream it. Save it. Get it.",
            "Your future self will thank you.",
            "Good things take time. Keep going!"
    };
    // class yang digunakan untuk menyimpan data riwayat tabungan
    public static class SavingsRecord { // MODUL 7 UDT (User Defined Type)
        public LocalDate date;
        public double amount;
        public String note;
        public SavingsRecord(LocalDate date, double amount, String note) {
            this.date = date;
            this.amount = amount;
            this.note = note;
        }
    }

    public BorderPane createLayout(Stage s) {
        this.stage = s;
        rp.setMaximumFractionDigits(0);
        BorderPane root = new BorderPane(); // root merupakan objek dari class BorderPane, MODUL 5
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setLeft(sideBar());

        content = new VBox(20); // jarak antar antarasi dlm piksel
        content.setPadding(new Insets(28)); // jarak bagian dalam

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + "; -fx-border-color: transparent;");
        root.setCenter(sp); // menampilkan area konten yang ditengah

        show("Beranda"); // menampilkan ini jadi halaman awal atau utama
        return root; // mengembalikan susunan tampilan ke main java
    }
    // MODUL 4 METHOD
    private VBox sideBar() {
        VBox v = new VBox(18); // merupakan objek dari class VBox, MODUL 5 "OBJECT"
        v.setPadding(new Insets(30, 18, 25, 18));
        v.setPrefWidth(275);
        v.setStyle("-fx-background-color: #FFE3EF; -fx-border-color: #F8C5D9; -fx-border-width: 0 1 0 0;");

        Label logo = new Label("WishLog");
        logo.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + DARK_PINK + ";");

        Button b1 = mBtn("⌂", "Beranda");
        Button b2 = mBtn("♡", "Wishlist");
        Button b3 = mBtn("◉", "Tabungan");
        Button b4 = mBtn("🕒", "Riwayat");

        // Tombol Reset Data di bawah tombol Riwayat
        Button btnReset = new Button("🗑   Reset Data");
        btnReset.setMaxWidth(Double.MAX_VALUE);
        btnReset.setMinHeight(45);
        btnReset.setAlignment(Pos.CENTER_LEFT);
        btnReset.setPadding(new Insets(0, 16, 0, 18));
        btnReset.setStyle("-fx-background-color: #FFD1DC; -fx-background-radius: 16; -fx-text-fill: #99334D; -fx-font-size: 15px; -fx-font-weight: bold; -fx-cursor: hand;");

        // Aksi ketika tombol Reset diklik dengan konfirmasi Alert
        btnReset.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Apakah kamu yakin ingin menghapus seluruh data wishlist dan riwayat tabungan?", ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Konfirmasi Reset Data");
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    wishlist.clear();
                    savingsHistory.clear();
                    totalSavings = 0;
                    show(page);
                    updSum();
                }
            });
        });
// MODUL 5
        b1.setOnAction(e -> show("Beranda"));
        if (btnWishRef != null) btnWishRef.setOnAction(e -> show("Wishlist"));
        b3.setOnAction(e -> show("Tabungan"));
        b4.setOnAction(e -> show("Riwayat"));

        lQuote = new Label(quotes[0]);
        lQuote.setWrapText(true);
        lQuote.setAlignment(Pos.CENTER);
        lQuote.setStyle("-fx-background-color: #FFF8E8; -fx-background-radius: 20; -fx-padding: 18; -fx-font-size: 13px; -fx-text-fill: #80546A; -fx-font-style: italic;");

        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(3), e -> lQuote.setText(quotes[new Random().nextInt(quotes.length)])));
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);
        v.getChildren().addAll(logo, b1, b2, b3, b4, btnReset, sp, lQuote);
        return v;
    }

    private Button mBtn(String icon, String name) {
        Button b = new Button(icon + "   " + name);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(50); // tinggi minimum tombol 50 pksl
        b.setAlignment(Pos.CENTER_LEFT); // ngatur posisi icon sebelah kiri
        b.setPadding(new Insets(0, 16, 0, 18)); // jarak bagian dlm tombol
        b.setStyle(menuStyle(false)); // memberikan tampilan tombol tidak aktik

        menuButtons.put(name, b);
// dibawah ini pngkondisian if, efek kursor kalau kalau di arahkan
        b.setOnMouseEntered(e -> {
            if (!page.equals(name)) { // MODUL 2 PENGKONDISIAN "IF"
                b.setStyle(menuHoverStyle());
            }
        });

        b.setOnMouseExited(e -> updateActiveMenu());

        if (name.equals("Wishlist")) btnWishRef = b;
        return b;
    }
    // ini untuk ngatur warna kalo misal di klik jd warna ungu
    private String menuStyle(boolean active) {
        if (active) { // MODUL 2 PENGKONDISIAN "IF ELSE"
            return "-fx-background-color: " + ACTIVE_MENU + ";"
                    + "-fx-background-radius: 16;"
                    + "-fx-border-color: #B49BCF;"
                    + "-fx-border-radius: 16;"
                    + "-fx-border-width: 1;"
                    + "-fx-text-fill: #49304F;"
                    + "-fx-font-size: 16px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-cursor: hand;"
                    + "-fx-effect: dropshadow(gaussian, rgba(73,48,79,0.16), 8, 0, 0, 2);";
        }

        return "-fx-background-color: transparent;"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: transparent;"
                + "-fx-text-fill: #583B58;"
                + "-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;";
    }
    // kalo yang dibawah ngatur warna kalau misalnya cursor di arahakan ke menu yang mn, wrnanya ungu muda
    private String menuHoverStyle() {
        return "-fx-background-color: #F4EAF9;"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: #E2D2EF;"
                + "-fx-border-radius: 16;"
                + "-fx-text-fill: #49304F;"
                + "-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;";
    }

    private void updateActiveMenu() {
        for (Map.Entry<String, Button> entry : menuButtons.entrySet()) { // MODUL 3 perulangan for
            entry.getValue().setStyle(menuStyle(entry.getKey().equals(page))); // menampilkan tombol nama menu yang sedang aktif
        }
    }

    private void show(String p) { // mengatur perpindahan halaman
        page = p;
        updateActiveMenu();
        content.getChildren().clear();
// pengondisian if-else if untuk menentukan halaman yang harus ditampilkan
        if (p.equals("Beranda")) { // MODUL 2 "IF ELSE IF ELSE"
            content.getChildren().addAll(hdr("hi!, welcome to WishLog ★", "Turn your wishes into reality, one step at a time ୨୧"), summary(), shortcuts(), sTitle("Wishlist Terbaru"), grid());
        } else if (p.equals("Wishlist")) {
            Button add = new Button("+ Tambah Wishlist");
            add.setStyle("-fx-background-color: " + PINK + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 10 18; -fx-cursor: hand;");
            add.setOnAction(e -> addDialog());

            VBox titleBox = new VBox(4,
                    new Label("My Wishlist") {{ setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";"); }},
                    new Label("Semua barang impianmu") {{ setStyle("-fx-text-fill: #8C718B;"); }}
            );

            Region r = new Region();
            HBox.setHgrow(r, Priority.ALWAYS);

            HBox top = new HBox(titleBox, r, add, logoTag());
            top.setAlignment(Pos.CENTER_LEFT);
            top.setSpacing(15);

            content.getChildren().addAll(top, grid());
        } else if (p.equals("Tabungan")) {
            content.getChildren().addAll(hdr("Kalender Tabungan ◉", "Klik tanggal di bawah untuk mencatat tabunganmu."), fullCalendarPage());
        } else if (p.equals("Riwayat")) {
            content.getChildren().addAll(hdr("Riwayat Tabungan 🕒", "Daftar uang yang sudah kamu tabung berdasarkan waktu."), historyView());
        }
    }

    private HBox hdr(String t, String sub) {
        VBox v = new VBox(4,
                new Label(t) {{ setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";"); }},
                new Label(sub) {{ setStyle("-fx-text-fill: #8C718B;"); }}
        );
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        HBox h = new HBox(v, r, logoTag());
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private Label logoTag() {
        Label lbl = new Label("(˶˃ᆺ˂˶) WishLog");
        lbl.setPadding(new Insets(10, 18, 10, 18));
        lbl.setStyle("-fx-background-color: #FFE3EF; -fx-background-radius: 20; -fx-text-fill: " + DARK_PINK + "; -fx-font-weight: bold;");
        return lbl;
    }
    // tampilan beranda yang tiga atas
    private HBox summary() {
        lWish = new Label("0");
        lWish.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        lSave = new Label(rp.format(totalSavings));
        lSave.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        lAch = new Label("0");
        lAch.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        updSum();

        HBox h = new HBox(15, sCard("♡ Total Wishlist", lWish, "#FFE3EF"), sCard("◉ Total Tabungan", lSave, "#DFECFF"), sCard("★ Tercapai", lAch, "#FFF1C9"));
        h.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));
        return h;
    }

    private VBox sCard(String t, Label val, String bg) {
        Label titleLbl = new Label(t);
        titleLbl.setStyle("-fx-text-fill: #765A78;");

        VBox v = new VBox(8, titleLbl, val);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 15;");
        return v;
    }

    private void updSum() { // MODUL 2 "NESTED IF" tapi ini yang berdiri sendiri
        if (lWish != null) lWish.setText(String.valueOf(wishlist.size()));
        if (lSave != null) lSave.setText(rp.format(totalSavings));
        if (lAch != null) lAch.setText(String.valueOf(wishlist.stream().filter(w -> totalSavings >= w.price).count()));
    }

    private HBox shortcuts() {
        HBox h = new HBox(15, scCard("♡", "Wishlist", PINK, () -> show("Wishlist")), scCard("◉", "Tabungan", BLUE, () -> show("Tabungan")));
        h.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));
        return h;
    }

    private VBox scCard(String icon, String title, String color, Runnable act) {
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 24px; -fx-text-fill: " + DARK_PINK + ";");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        VBox v = new VBox(8, iconLbl, titleLbl);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 15; -fx-cursor: hand;");
        v.setOnMouseClicked(e -> act.run());
        return v;
    }

    private Label sTitle(String t) {
        Label lbl = new Label(t);
        lbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        return lbl;
    }

    private GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(15);
        g.setVgap(15);
        for(int i = 0; i < 3; i++) { // MODUL 3 PERULANGAN "FOR"
            g.getColumnConstraints().add(new ColumnConstraints() {{ setPercentWidth(33.33); }});
        }

        if (wishlist.isEmpty()) {
            g.add(new Label("Belum ada wishlist. Yuk tambahkan!"), 0, 0);
            return g;
        }

        for (int i = 0; i < wishlist.size(); i++) { // MODUL 3 PERULANGAN "FOR"
            WishlistItem item = wishlist.get(i);
            boolean ok = totalSavings >= item.price;

            Label nameLbl = new Label(item.name);
            nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: " + TEXT + ";");

            Label priceLbl = new Label("Harga: " + rp.format(item.price));
            priceLbl.setStyle("-fx-text-fill: #66506B;");

            Label descLbl = new Label(item.description.isEmpty() ? "Tanpa catatan" : item.description);
            descLbl.setStyle("-fx-text-fill: #8C718B; -fx-font-size: 12px;");

            Label statusLbl = new Label(ok ? "✓ Target Tercapai!" : "Belum Cukup");
            statusLbl.setStyle("-fx-text-fill: " + (ok ? "#1E4620" : DARK_PINK) + "; -fx-font-weight: bold;");

            VBox card = new VBox(8, nameLbl, priceLbl, descLbl, statusLbl);
            card.setPadding(new Insets(15));
            card.setStyle("-fx-background-color: " + (ok ? "#EAF8EA" : "#FCE8EF") + "; -fx-background-radius: 15; -fx-border-color: " + (ok ? "#A3E4A4" : DARK_PINK) + "; -fx-border-radius: 15;");

            Button del = new Button("Hapus Wishlist");
            del.setStyle("-fx-background-color: transparent; -fx-text-fill: " + DARK_PINK + "; -fx-cursor: hand; -fx-padding: 0;");
            del.setOnAction(e -> {
                wishlist.remove(item);
                show(page);
                updSum();
            });

            card.getChildren().add(del);
            g.add(card, i % 3, i / 3);
        }
        return g;
    }

    // HALAMAN FULL KALENDER DENGAN BACKGROUND #C9B5E0
    private VBox fullCalendarPage() {
        VBox calendarContainer = new VBox(15);
        calendarContainer.setPadding(new Insets(25));
        calendarContainer.setStyle("-fx-background-color: #C9B5E0; -fx-background-radius: 20;");

        // Header Navigasi Bulan (<< Bulan Tahun >>)
        Label monthTitle = new Label();
        monthTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #36224A;");

        Button prevBtn = new Button("❮ Bulan Sebelumnya");
        prevBtn.setStyle("-fx-background-color: #F4EEF8; -fx-text-fill: #36224A; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand;");
        prevBtn.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            show("Tabungan"); // Refresh halaman
        });

        Button nextBtn = new Button("Bulan Berikutnya ❯");
        nextBtn.setStyle("-fx-background-color: #F4EEF8; -fx-text-fill: #36224A; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand;");
        nextBtn.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            show("Tabungan"); // Refresh halaman
        });
// ngatur tata letak bisa geser kanan kiri
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox navBar = new HBox(15, prevBtn, leftSpacer, monthTitle, rightSpacer, nextBtn);
        navBar.setAlignment(Pos.CENTER);

        String[] namaBulan = {
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        };
        monthTitle.setText(namaBulan[currentYearMonth.getMonthValue() - 1]
                + " " + currentYearMonth.getYear());

        // Grid Kalender (7 Kolom untuk Hari)
        GridPane calGrid = new GridPane();
        calGrid.setHgap(8);
        calGrid.setVgap(8);
        for (int i = 0; i < 7; i++) {
            calGrid.getColumnConstraints().add(new ColumnConstraints() {{ setPercentWidth(14.28); }});
        }

        // Nama-nama Hari
        String[] days = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
        for (int i = 0; i < 7; i++) { // menampilkan 7 nama hari di kalender MODUL 3
            Label dayLbl = new Label(days[i]);
            dayLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #36224A; -fx-font-size: 14px;");
            dayLbl.setAlignment(Pos.CENTER);
            dayLbl.setMaxWidth(Double.MAX_VALUE);
            calGrid.add(dayLbl, i, 0);
        }

        // Hitung tanggal awal bulan
        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1 = Senin, 7 = Minggu
        int daysInMonth = currentYearMonth.lengthOfMonth();

        int row = 1;
        int col = dayOfWeek - 1;

        for (int day = 1; day <= daysInMonth; day++) { // MODUL 3 PERULANGAN "FOR" ini untuk kalender
            LocalDate date = currentYearMonth.atDay(day);

            // Cek apakah ada tabungan pada tanggal ini
            double dayTotal = savingsHistory.stream()
                    .filter(s -> s.date.equals(date))
                    .mapToDouble(s -> s.amount)
                    .sum();

            VBox dayBox = new VBox(5);
            dayBox.setPadding(new Insets(10));
            dayBox.setMinHeight(85);

            String cardBg = (dayTotal > 0) ? "#E5D9F2" : "#F4EEF8";
            dayBox.setStyle("-fx-background-color: " + cardBg + "; -fx-background-radius: 12; -fx-cursor: hand; -fx-border-color: #B19CD9; -fx-border-radius: 12;");

            Label dateNum = new Label(String.valueOf(day));
            dateNum.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #36224A;");

            dayBox.getChildren().add(dateNum);

            if (dayTotal > 0) {
                Label savingLbl = new Label("Rp " + (int)dayTotal);
                savingLbl.setStyle("-fx-text-fill: #256b32; -fx-font-weight: bold; -fx-font-size: 11px;");
                dayBox.getChildren().add(savingLbl);
            }

            // Aksi saat kotak tanggal diklik
            dayBox.setOnMouseClicked(e -> openEstheticSavingsPopup(date));

            calGrid.add(dayBox, col, row);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }

        calendarContainer.getChildren().addAll(navBar, new Separator(), calGrid);
        return calendarContainer;
    }

    // POPUP INPUT TABUNGAN
    private void openEstheticSavingsPopup(LocalDate date) {
        Stage d = new Stage();
        d.initModality(Modality.WINDOW_MODAL);
        d.initOwner(stage);
        d.setTitle("Catat Tabungan");

        Label title = new Label("✨ Tabungan Tanggal: " + date.toString());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #36224A;");

        TextField tfNom = new TextField();
        tfNom.setPromptText("Nominal uang (Contoh: 50000)");
        tfNom.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-background-color: white;");

        TextField tfNote = new TextField();
        tfNote.setPromptText("Catatan (Contoh: Nabung dari sisa jajan)");
        tfNote.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-background-color: white;");

        Button save = new Button("Simpan Tabungan 💜");
        save.setStyle("-fx-background-color: #8A6FAD; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");

        save.setOnAction(e -> { // MODUL 2 "NESTED IF"
            try {
                double amt = Double.parseDouble(tfNom.getText().trim());

                if (amt <= 0) {
                    new Alert(Alert.AlertType.WARNING,
                            "Nominal tabungan harus lebih dari 0.").showAndWait();
                    return;
                }

                totalSavings += amt;
                savingsHistory.add(new SavingsRecord(date, amt, tfNote.getText().trim())); // membuat objek baru dari class SavingsRecord menggunakan kata kunci new MODUL 5 "OBEJCT"
                updSum();
                d.close();
                show("Tabungan");
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.WARNING,
                        "Masukkan nominal tabungan menggunakan angka.").showAndWait();
            }
        });

        Button cancel = new Button("Batal");
        cancel.setStyle("-fx-background-color: #E2E2E2; -fx-text-fill: #333333; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");
        cancel.setOnAction(e -> d.close());

        HBox hb = new HBox(10, save, cancel);
        hb.setAlignment(Pos.CENTER_RIGHT);

        VBox vb = new VBox(14,
                title,
                new Label("Nominal (Rp):") {{ setStyle("-fx-text-fill: #36224A; -fx-font-weight: bold;"); }}, tfNom,
                new Label("Catatan:") {{ setStyle("-fx-text-fill: #36224A; -fx-font-weight: bold;"); }}, tfNote,
                new Separator(), hb
        );
        vb.setPadding(new Insets(24));
        vb.setStyle("-fx-background-color: #E5D9F2; -fx-background-radius: 18; -fx-border-color: #C9B5E0; -fx-border-radius: 18;");

        d.setScene(new Scene(vb, 420, 320));
        d.setResizable(false);
        d.showAndWait();
    }

    // HALAMAN RIWAYAT TABUNGAN
    private VBox historyView() {
        VBox list = new VBox(10);

        if (savingsHistory.isEmpty()) { // MODUL 2 "PERULANGAN"
            list.getChildren().add(new Label("Belum ada riwayat tabungan. Yuk klik tanggal di menu Kalender Tabungan!"));
            return list;
        }

        savingsHistory.sort((a, b) -> b.date.compareTo(a.date)); // dari yg baru ke yg lama

        for (SavingsRecord rec : savingsHistory) { // MODUL 3
            Label dateLbl = new Label("📅 " + rec.date.toString());
            dateLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

            Label amtLbl = new Label("+" + rp.format(rec.amount));
            amtLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #256b32;");

            Label noteLbl = new Label(rec.note.isEmpty() ? "Tanpa catatan" : "Catatan: " + rec.note);
            noteLbl.setStyle("-fx-text-fill: #765A78; -fx-font-size: 12px;");

            VBox card = new VBox(5, dateLbl, amtLbl, noteLbl);
            card.setPadding(new Insets(14));
            card.setStyle("-fx-background-color: #EAF8EA; -fx-background-radius: 12; -fx-border-color: #A3E4A4; -fx-border-radius: 12;");
            list.getChildren().add(card);
        }

        VBox mainBox = new VBox(15, sTitle("Daftar Riwayat Masuk"), list);
        return mainBox;
    }

    private void addDialog() {
        Stage d = new Stage();
        d.initModality(Modality.WINDOW_MODAL);
        d.initOwner(stage);
        d.setTitle("Tambah Wishlist Baru");

        TextField tfName = new TextField();
        tfName.setPromptText("Nama Barang");
        tfName.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-background-color: white;");

        TextField tfPrice = new TextField();
        tfPrice.setPromptText("Harga (Angka)");
        tfPrice.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-background-color: white;");

        TextField tfDesc = new TextField();
        tfDesc.setPromptText("Catatan / Link");
        tfDesc.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-background-color: white;");

        Button ok = new Button("Simpan ♡");
        ok.setStyle("-fx-background-color: #5B9A46; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");
        ok.setOnAction(e -> {
            try {
                double p = Double.parseDouble(tfPrice.getText());
                wishlist.add(new WishlistItem(tfName.getText(), p, tfDesc.getText()));
                show(page);
                updSum();
                d.close();
            } catch(Exception ignored){}
        });

        Button cancel = new Button("Batal");
        cancel.setStyle("-fx-background-color: #E2E2E2; -fx-text-fill: #333333; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20; -fx-cursor: hand;");
        cancel.setOnAction(e -> d.close());

        HBox hb = new HBox(10, ok, cancel);
        hb.setAlignment(Pos.CENTER_RIGHT);

        VBox vb = new VBox(12,
                new Label("✨ Tambah Barang Impian") {{ setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2D4A22;"); }},
                new Label("Nama:") {{ setStyle("-fx-text-fill: #3A5F2F; -fx-font-weight: bold;"); }}, tfName,
                new Label("Harga (Rp):") {{ setStyle("-fx-text-fill: #3A5F2F; -fx-font-weight: bold;"); }}, tfPrice,
                new Label("Catatan:") {{ setStyle("-fx-text-fill: #3A5F2F; -fx-font-weight: bold;"); }}, tfDesc,
                new Separator(), hb
        );
        vb.setPadding(new Insets(24));
        vb.setStyle("-fx-background-color: #E0F8C7; -fx-background-radius: 15;");

        d.setScene(new Scene(vb, 400, 380));
        d.setResizable(false);
        d.showAndWait();
    }
}
