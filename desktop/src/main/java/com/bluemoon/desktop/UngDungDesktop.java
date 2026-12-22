package com.bluemoon.desktop;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * BlueMoon desktop (Sprint 4, S4-DT-01…04, Part-05 Hoàng Tùng Lâm).
 * Luồng: đọc cấu hình → (lần đầu) hộp Cấu hình kết nối → kiểm tra/khởi động backend → chờ điểm sức khỏe UP
 * → hiện giao diện hiện có (login.html) trong WebView. Đóng cửa sổ → dừng backend do app khởi động.
 * Không thay nghiệp vụ: mọi kiểm tra quyền, phiếu thu, chống thu trùng vẫn nằm ở backend Spring Boot + MySQL.
 */
public class UngDungDesktop extends Application {
    private CauHinhDesktop cauHinh;
    private QuanLyBackend backend;
    private Stage stage;
    private Label trangThai;
    private WebView webView;
    private CauNoiJs cauNoi;
    private Path thuMucTuKiemTra;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        for (String a : getParameters().getRaw()) {
            if (a.startsWith("--tu-kiem-tra")) {
                String tm = a.contains("=") ? a.substring(a.indexOf('=') + 1) : "ket-qua-tu-kiem-tra";
                thuMucTuKiemTra = Paths.get(tm).toAbsolutePath();
            }
        }
        cauHinh = CauHinhDesktop.tai();
        backend = new QuanLyBackend(cauHinh);
        stage.setTitle("BlueMoon – Quản lý chung cư (desktop)");
        stage.setWidth(1280);
        stage.setHeight(820);
        stage.setScene(new Scene(manHinhCho(), 1280, 820));
        stage.setOnCloseRequest(ev -> dongUngDung());
        stage.show();
        if (thuMucTuKiemTra == null && cauHinh.canHoiCauHinh() && !hopCauHinh(true)) {
            dongUngDung();
            return;
        }
        ketNoiBackend();
    }

    private BorderPane manHinhCho() {
        Label tieuDe = new Label("🌙 BlueMoon");
        tieuDe.setFont(Font.font(28));
        trangThai = new Label("Đang kiểm tra backend…");
        VBox v = new VBox(16, tieuDe, new ProgressIndicator(), trangThai);
        v.setAlignment(Pos.CENTER);
        BorderPane p = new BorderPane(v);
        p.setStyle("-fx-background-color: #f4f7fb;");
        return p;
    }

    /** Hộp cấu hình kết nối MySQL. Trả false nếu người dùng hủy. */
    private boolean hopCauHinh(boolean lanDau) {
        Dialog<ButtonType> d = new Dialog<>();
        d.initOwner(stage);
        d.setTitle(lanDau ? "Cấu hình lần đầu" : "Cấu hình kết nối");
        d.setHeaderText("Kết nối MySQL cho BlueMoon. Thông tin chỉ lưu trên máy này (" + cauHinh.file() + ").");
        TextField url = new TextField(cauHinh.dbUrl);
        url.setPrefColumnCount(48);
        TextField user = new TextField(cauHinh.dbUser);
        PasswordField mk = new PasswordField();
        mk.setText(cauHinh.dbPassword);
        TextField cong = new TextField(String.valueOf(cauHinh.cong));
        CheckBox luuMk = new CheckBox("Lưu mật khẩu MySQL trên máy này");
        luuMk.setSelected(true);
        GridPane g = new GridPane();
        g.setHgap(8);
        g.setVgap(8);
        g.setPadding(new Insets(12));
        g.addRow(0, new Label("DB URL"), url);
        g.addRow(1, new Label("Tài khoản MySQL"), user);
        g.addRow(2, new Label("Mật khẩu MySQL"), mk);
        g.addRow(3, new Label("Cổng backend"), cong);
        g.add(luuMk, 1, 4);
        d.getDialogPane().setContent(g);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> kq = d.showAndWait();
        if (kq.isEmpty() || kq.get() != ButtonType.OK) return false;
        cauHinh.dbUrl = url.getText().trim();
        cauHinh.dbUser = user.getText().trim();
        cauHinh.dbPassword = mk.getText();
        try {
            cauHinh.cong = Integer.parseInt(cong.getText().trim());
        } catch (NumberFormatException ex) {
            cauHinh.cong = 8080;
        }
        try {
            cauHinh.luu(luuMk.isSelected());
        } catch (Exception ex) {
            baoLoi("Không lưu được cấu hình", ex.getMessage(), null);
        }
        return true;
    }

    private void ketNoiBackend() {
        Thread t = new Thread(() -> {
            try {
                QuanLyBackend.KetQuaKiemTra kq = backend.kiemTra();
                if (kq.trangThai() == QuanLyBackend.TrangThai.CHUA_CHAY) {
                    if (cauHinh.cheDo == CauHinhDesktop.CheDo.KET_NOI) {
                        hienLoiKetNoi("Không có backend đang chạy ở " + cauHinh.urlGoc() + " (chế độ KET_NOI không tự khởi động).");
                        return;
                    }
                    capNhat("Đang khởi động backend Spring Boot…");
                    backend.khoiDong();
                    kq = backend.choSanSang(120, this::capNhat);
                } else {
                    capNhat("Đã có backend đang chạy, kết nối…");
                }
                switch (kq.trangThai()) {
                    case SAN_SANG -> Platform.runLater(this::hienGiaoDien);
                    case CSDL_LOI -> hienLoiKetNoi("Backend đã chạy nhưng không kết nối được MySQL.\n" + kq.thongBao());
                    default -> hienLoiKetNoi(kq.thongBao());
                }
            } catch (IllegalStateException ex) {
                hienLoiKetNoi(ex.getMessage());
            } catch (Exception ex) {
                hienLoiKetNoi("Lỗi khi khởi động backend: " + ex);
            }
        }, "khoi-dong-backend");
        t.setDaemon(true);
        t.start();
    }

    private void capNhat(String s) {
        Platform.runLater(() -> trangThai.setText(s));
    }

    private void hienLoiKetNoi(String thongBao) {
        if (thuMucTuKiemTra != null) {
            TuKiemTra.ghiLoiNghiem(thuMucTuKiemTra, thongBao + "\n" + backend.duoiNhatKy(40));
            Platform.runLater(this::dongUngDung);
            return;
        }
        Platform.runLater(() -> {
            String log = backend.duoiNhatKy(25);
            ButtonType thuLai = new ButtonType("Sửa cấu hình và thử lại");
            Alert a = new Alert(Alert.AlertType.ERROR, thongBao, thuLai, ButtonType.CLOSE);
            a.initOwner(stage);
            a.setTitle("BlueMoon chưa sẵn sàng");
            a.setHeaderText("Không mở được giao diện");
            if (!log.isBlank()) {
                TextArea ta = new TextArea(log);
                ta.setEditable(false);
                ta.setPrefRowCount(12);
                a.getDialogPane().setExpandableContent(ta);
            }
            Optional<ButtonType> kq = a.showAndWait();
            if (kq.isPresent() && kq.get() == thuLai && hopCauHinh(false)) {
                backend.dung();
                backend = new QuanLyBackend(cauHinh);
                ketNoiBackend();
            } else {
                dongUngDung();
            }
        });
    }

    private void hienGiaoDien() {
        webView = new WebView();
        WebEngine engine = webView.getEngine();
        engine.setUserDataDirectory(cauHinh.thuMuc().resolve("webview").toFile());
        cauNoi = new CauNoiJs(engine, stage, thuMucTuKiemTra);
        engine.setOnAlert(ev -> baoLoi("BlueMoon", ev.getData(), null));
        engine.setConfirmHandler(s -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, s, ButtonType.OK, ButtonType.CANCEL);
            a.initOwner(stage);
            return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
        });
        engine.setPromptHandler(p -> new TextInputDialog(p.getDefaultValue()).showAndWait().orElse(null));
        // Gắn cầu nối ngay khi có document mới (trước khi script của trang chạy xong) và nhắc lại khi tải xong
        engine.documentProperty().addListener((o, cu, moi) -> ganCauNoi(engine));
        engine.getLoadWorker().stateProperty().addListener((o, cu, moi) -> {
            if (moi == Worker.State.SUCCEEDED) ganCauNoi(engine);
            if (moi == Worker.State.FAILED) baoLoi("Không tải được trang", engine.getLocation(), null);
        });
        Button veTrangChu = new Button("⟳ Tải lại");
        veTrangChu.setOnAction(ev -> engine.reload());
        Label phienBan = new Label("Backend: " + cauHinh.urlGoc() + (backend.daTuKhoiDong() ? " (do app khởi động)" : " (có sẵn)"));
        HBox thanh = new HBox(10, veTrangChu, phienBan);
        thanh.setPadding(new Insets(4, 8, 4, 8));
        thanh.setAlignment(Pos.CENTER_LEFT);
        BorderPane goc = new BorderPane(webView);
        goc.setBottom(thanh);
        stage.getScene().setRoot(goc);
        engine.load(cauHinh.urlGoc() + "/login.html");
        if (thuMucTuKiemTra != null) new TuKiemTra(this, engine, webView, thuMucTuKiemTra).batDau();
    }

    private void ganCauNoi(WebEngine engine) {
        try {
            JSObject w = (JSObject) engine.executeScript("window");
            w.setMember("bluemoonDesktop", cauNoi);
            engine.executeScript("window.print = function(){ window.bluemoonDesktop.inTrang(); };");
        } catch (Exception ignored) {
            // trang chưa sẵn sàng; sẽ gắn lại khi tải xong
        }
    }

    private void baoLoi(String tieuDe, String noiDung, String chiTiet) {
        if (thuMucTuKiemTra != null) return;
        Alert a = new Alert(Alert.AlertType.INFORMATION, noiDung, ButtonType.OK);
        a.initOwner(stage);
        a.setTitle(tieuDe);
        a.setHeaderText(null);
        a.showAndWait();
    }

    /** Đóng app: dừng backend do app khởi động (giải phóng cổng + kết nối MySQL), rồi thoát JavaFX. */
    void dongUngDung() {
        boolean daDung = backend != null && backend.dung();
        if (thuMucTuKiemTra != null) TuKiemTra.ghiDong(thuMucTuKiemTra, backend, daDung);
        Platform.exit();
    }

    @Override
    public void stop() {
        if (backend != null) backend.dung();
    }

    CauNoiJs cauNoi() { return cauNoi; }
    QuanLyBackend backend() { return backend; }
}
