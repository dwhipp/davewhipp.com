//******************************************************************************
//
// poolTable.java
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



class poolTable 
{

	private int m_height;
	private int m_width;
	private Color m_colour;

	private int m_numberOfBalls;
	private poolBall m_poolBalls[];
	private poolBall m_storedBalls[];

	private int m_numberOfPockets;
	private pocket m_pockets[];

	private int m_numberOfCushions;
	private cushion m_cushions[];

	private xyVector m_replacements[];

	poolCue m_cue;

	public void restore () 
	{
		int i;
		for (i = 0; i<m_numberOfBalls; i++)
		{
			m_poolBalls[i].reset( m_storedBalls[i]);
		}
	}

	public void store () 
	{
		int i;
		m_storedBalls = new poolBall[m_numberOfBalls];
		for (i = 0; i<m_numberOfBalls; i++)
		{
			m_storedBalls[i] = new poolBall(m_poolBalls[i]);
		}
	}


	void doCollision(int ballNumber)
	{
		int i;
		poolBall ball = m_poolBalls[ballNumber];

		for (i=0; i<m_numberOfCushions; i++)
		{
			m_cushions[i].bounce(ball);
		}

		for (i = 0; i<m_numberOfBalls; i++)
		{
			if ((m_poolBalls[i] != ball) && ball.testCollision(m_poolBalls[i]))
			{
				ball.Collide(m_poolBalls[i]);
			}
		}

		for (i = 0; i < m_numberOfPockets; i++)
		{
			if (m_pockets[i].testPot(ball))
			{
				ball.m_velocity = new xyVector(0,0);
				ball.m_spin = new xyVector(0,0);
				ball.m_position = new xyVector(-100,-100);

				if (ballNumber > 6) // reds
				{
					m_numberOfBalls--;
					m_poolBalls[ballNumber] = m_poolBalls[m_numberOfBalls];
					javaTest.m_bRepaintAll = true;
				}
				else
				{
					if (ballNumber < m_numberOfBalls - 1)
					{
						ball.m_position = new xyVector(m_replacements[ballNumber]);
					}
					else
					{
						javaTest.m_bRepaintAll = true;
						m_numberOfBalls--;
						if (m_numberOfBalls <= 0)
						{
							javaTest.reset();
						}
					}
				}
			}
		}

	}

	poolTable(int w, int h)
	{
		m_height = h;
		m_width = w;
		m_colour = Color.green;

		int r=11;
		Color c;
		m_numberOfBalls = 17;
		m_poolBalls = new poolBall[m_numberOfBalls];
		m_replacements = new xyVector[7];
		m_replacements[0] = new xyVector(w*3/4, h/2 + 3*r);
		m_poolBalls[0] = new poolBall(new xyVector(m_replacements[0]), r, Color.white);
		m_replacements[6] = new xyVector(w*3/4, h/4);
		m_poolBalls[6] = new poolBall(new xyVector(m_replacements[6]), r, Color.yellow);
		c = new Color(0, 170, 0); // dark green;
		m_replacements[5] = new xyVector(w*3/4, h*3/4);
		m_poolBalls[5] = new poolBall(new xyVector(m_replacements[5]), r, c);
		c = new Color(190,150,0);//brown
		m_replacements[4] = new xyVector(w*3/4, h/2);
		m_poolBalls[4] = new poolBall(new xyVector(m_replacements[4]), r, c);
		m_replacements[3] = new xyVector(w/2, h/2);
		m_poolBalls[3] = new poolBall(new xyVector(m_replacements[3]), r, Color.blue);
		m_replacements[2] = new xyVector(w*3/8, h/2);
		m_poolBalls[2] = new poolBall(new xyVector(m_replacements[2]), r, Color.pink);
		m_replacements[1] = new xyVector(w/8, h/2);
		m_poolBalls[1] = new poolBall(new xyVector(m_replacements[1]), r, Color.black);
		
		double step = Math.sqrt(3)*r;
		int b = 7;
		for (int i=0; i<4; i++)
		{
			double x = w*3/8 - 2*r - i*step;
			double y = h/2 - r*i;
			for (int j= 0; j<=i; j++)
			{
				m_poolBalls[b++] = new poolBall(new xyVector(x,y), r, Color.red);
				y += r*2;
			}
		}


		m_numberOfPockets = 6;
		m_pockets = new pocket[m_numberOfPockets];
		m_pockets[0] = new pocket(0, 0, 24);
		m_pockets[1] = new pocket(0, m_height, 24);
		m_pockets[2] = new pocket(m_width, 0, 24);
		m_pockets[3] = new pocket(m_width, m_height, 24);
		m_pockets[4] = new pocket(m_width/2, 0, 20);
		m_pockets[5] = new pocket(m_width/2, m_height, 20);

		m_numberOfCushions = 6;
		m_cushions = new cushion[m_numberOfCushions];
		m_cushions[0] = new cushion(m_pockets[0], m_pockets[1], 17);
		m_cushions[1] = new cushion(m_pockets[1], m_pockets[5], -17);
		m_cushions[2] = new cushion(m_pockets[5], m_pockets[3], -17);
		m_cushions[3] = new cushion(m_pockets[3], m_pockets[2], -17);
		m_cushions[4] = new cushion(m_pockets[2], m_pockets[4], 17);
		m_cushions[5] = new cushion(m_pockets[4], m_pockets[0], 17);

		m_cue = new poolCue(m_poolBalls[0]);
	}

	void paintAll(Graphics g)
	{
		g.setColor(m_colour);

		g.fillRect(0, 0, m_width, m_height);

		paint(g);

	}

	void paint(Graphics g)
	{
		int i;

		g.clipRect(0, 0, m_width, m_height);

		m_cue.unPaint(g);
		m_poolBalls[0].paint(g);
		m_cue.paint(g);

		for (i = 1; i < m_numberOfBalls; i++)
		{
			m_poolBalls[i].paint(g);
		}

		for (i = 0; i < m_numberOfPockets; i++)
		{
			m_pockets[i].paint(g);
		}

		for (i = 0; i < m_numberOfCushions; i++)
		{
			m_cushions[i].paint(g);
		}

		m_cue.paint(g);

	}

	public void Animate()
	{
		for (int i = 0; i < m_numberOfBalls; i++)
		{
			if (m_poolBalls[i] != null)
			{
				if (m_poolBalls[i].Move())
				{
					doCollision(i);
				}
			}
		}

	}
}

