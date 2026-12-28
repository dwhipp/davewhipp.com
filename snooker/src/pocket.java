//******************************************************************************
//
// pocket.java
//
// Dave Whipp, date = sometime in 1996/97
//
//******************************************************************************

import java.applet.*;
import java.awt.*;
import java.lang.Math;

//==============================================================================
// Main Class for applet javaTest
//
//==============================================================================


class pocket
{
	xyVector m_position;
	int m_diameter;
	int radius() {return m_diameter/2;}

	pocket(int x, int y, int r)
	{
		m_position = new xyVector(x,y);
		m_diameter = r*2;
	}

	boolean testPot(poolBall ball)
	{
		xyVector v = new xyVector(ball.m_position);
		v.subtract(m_position);
		return v.magnitude() < radius();
	}

	void paint(Graphics g)
	{
		g.setColor(Color.black);
		g.fillOval((int)m_position.x() - radius(), (int)m_position.y() - radius(), m_diameter, m_diameter);
	}
}

