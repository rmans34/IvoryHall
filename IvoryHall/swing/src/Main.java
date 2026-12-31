import controller.CinemaController;
import view.CinemaView;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new CinemaController(new CinemaView()).start());
    }
}
