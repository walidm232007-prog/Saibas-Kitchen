package Game;

import java.awt.Color;
import java.awt.Graphics;
public class DamagePlatform {
	
	int x;
	int y;
	int width;
	int height;
	int damage;
	
	Color color1 = Color.decode("#8E27F5");
	Color color2 = Color.decode("#ff00ff");
	
	
	public DamagePlatform(int x, int y, int width, int height, int damage) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.damage = damage;
		
	}
	
	
	
	public void draw(Graphics g) {
		g.setColor(color1);
		g.fillRoundRect(x, y, width, height, 10, 10);
		g.setColor(color2);
		g.fillRoundRect(x+2, y+2, width-5, height-5, 10, 10);
	}

}
