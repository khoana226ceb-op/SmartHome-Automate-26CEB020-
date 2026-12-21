import view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {

        // Sử dụng giao diện theo phong cách Windows
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.out.println("Không thể tải giao diện Windows!");
            e.printStackTrace();
        }

        // Khởi chạy chương trình
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}