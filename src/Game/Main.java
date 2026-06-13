package Game;
import javax.swing.JFrame;

public class Main {
	public static void main(String[] args) {
		
		JFrame window = new JFrame("Saiba's Kitchen!");
		window.setSize(1920, 1080);
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		
		GamePanel panel = new GamePanel();
		window.add(panel);
		window.setVisible(true);
		panel.startGameLoop();
		panel.requestFocusInWindow();
		
	}

}
