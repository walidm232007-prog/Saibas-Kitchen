package Game;
import java.awt.Color;
import java.awt.Graphics;

public class Goal {
	
	int goalX;
	int goalY;
	int goalWidth;
	int goalHeight;
	
	public Goal(int goalX, int goalY, int goalWidth, int goalHeight) {
		this.goalX = goalX;
		this.goalY = goalY;
		this.goalWidth = goalWidth;
		this.goalHeight = goalHeight;
	}
	
	public void draw(Graphics g) {
		g.setColor(new Color(0, 255, 0, 100));
		g.fillRect(goalX, goalY, goalWidth, goalHeight);
	}

}
