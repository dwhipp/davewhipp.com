//******************************************************************************
//
// poolCue.java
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


class poolCue
{
	xyVector m_prevAnchorPoint;
	xyVector m_prevControlPoint;
	xyVector m_anchorPoint;
	xyVector m_controlPoint;
	xyVector m_impact;

	private boolean m_wasActive;
	poolBall m_targetBall;
	private boolean m_isActive;

	poolCue(poolBall ball)
	{
		m_wasActive = false;
		m_isActive = false;
		m_anchorPoint = ball.m_position;
		m_prevAnchorPoint = new xyVector(ball.m_position);
		m_controlPoint = new xyVector(ball.m_position);
		m_prevControlPoint = new xyVector(ball.m_position);

		m_targetBall = ball;
	}

	void activate(int x, int y)
	{
		m_anchorPoint = new xyVector(x,y);
		m_prevAnchorPoint = new xyVector(x,y);
		m_controlPoint = new xyVector(x,y);
		m_prevControlPoint = new xyVector(x, y);
		m_isActive = true;
	}

	void release(int x, int y)
	{
		drag(x, y);

		if (
			m_isActive
			&& ! m_anchorPoint.isEqualTo(m_controlPoint)
			&& m_targetBall.testCollision(m_anchorPoint)
		)
		{
			double strength = m_impact.magnitude();
			m_impact.scale((double) 1/ Math.sqrt(strength));
			xyVector spin = new xyVector(m_anchorPoint);
			spin.subtract(m_targetBall.m_position);
			spin.scale(strength / m_targetBall.radius());

			m_targetBall.impulse(m_impact, spin);


		}
		m_isActive = false;
	}

	final double m_cuePower = 5;
	void drag(int x, int y)
	{
		m_controlPoint = new xyVector(x, y);

		m_impact = new xyVector(m_anchorPoint);
		m_impact.subtract(m_controlPoint);
		m_impact.scale(m_cuePower/1000);

		if (m_impact.magnitude() > 1)
		{
			m_impact = m_impact.unit();
			m_controlPoint = new xyVector(m_impact);
			m_controlPoint.scale(-(double)1000/m_cuePower);
			m_controlPoint.add(m_anchorPoint);
		}
			
	}


	void unPaint(Graphics g)
	{
		if (m_wasActive)
		{
			g.setColor(Color.green);
			g.drawLine(
				(int)m_prevAnchorPoint.x(),
				(int)m_prevAnchorPoint.y(),
				(int)m_prevControlPoint.x(),
				(int)m_prevControlPoint.y()
			);

			m_wasActive = m_isActive;
		}
	}
	
	void paint(Graphics g)
	{

		m_prevAnchorPoint = new xyVector(m_anchorPoint);
		m_prevControlPoint = new xyVector(m_controlPoint);

		if (m_isActive)
		{
			g.setColor(Color.black);
			g.drawLine(
				(int)m_anchorPoint.x(),
				(int)m_anchorPoint.y(),
				(int)m_controlPoint.x(),
				(int)m_controlPoint.y()
			);
			m_wasActive = true;
		}

	}
	

}

