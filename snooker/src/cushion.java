//******************************************************************************
//
// cushion.java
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



class cushion
{
	boolean m_isHorizontal;
	int m_depthSign;
	int m_depth;
	xyVector m_end1;
	xyVector m_end2;
	xyVector m_corner1;
	xyVector m_corner2;
	pocket m_pocket1;
	pocket m_pocket2;

	cushion( pocket p1, pocket p2, int depth)
	{
		if (depth > 0)
		{
			m_depthSign = 1;
			m_depth = depth;
		}
		else
		{
			m_depthSign = -1;
			m_depth = depth * -1;
		}

		m_end1 = new xyVector(p1.m_position);
		m_end2 = new xyVector(p2.m_position);
		m_pocket1 = p1;
		m_pocket2 = p2;

		m_isHorizontal = m_end1.y() == m_end2.y();

		if (m_isHorizontal)
		{
			if (m_end1.x() > m_end2.x())
			{
				m_end1 = new xyVector(p2.m_position);
				m_end2 = new xyVector(p1.m_position);
				m_pocket1 = p2;
				m_pocket2 = p1;
			}
			m_end1.add(m_pocket1.radius(), 0);
			m_end2.subtract(m_pocket2.radius(), 0);
		}
		else
		{
			if (m_end1.y() > m_end2.y())
			{
				m_end1 = new xyVector(p2.m_position);
				m_end2 = new xyVector(p1.m_position);
				m_pocket1 = p2;
				m_pocket2 = p1;
			}
			m_end1.add(0, m_pocket1.radius());
			m_end2.subtract(0, m_pocket2.radius());
		}

		m_corner1 = new xyVector(m_end1);
		m_corner2 = new xyVector(m_end2);

		if (m_isHorizontal)
		{
			m_corner1.add(m_depth, depth);
			m_corner2.add(-m_depth, depth);
		}
		else
		{
			m_corner1.add(depth, m_depth);
			m_corner2.add(depth, -m_depth);
		}
	}

	void bounce (poolBall ball)
	{
		int left;
		int right;
		int top;
		int bottom;
		int r;

		r = ball.radius();

		if (m_isHorizontal)
		{
			if (((ball.m_position.y() - m_corner1.y()) * m_depthSign) > r) {return;}
			left = (int)m_end1.x() - r;
			if (ball.m_position.x() < left) {return;}
			right = (int)m_end2.x() + r;
			if (ball.m_position.x() > right) {return;}
			left += m_depth + r;
			right -= m_depth + r;
			if ((ball.m_position.x() > left) && (ball.m_position.x() < right))
			{
				if (ball.m_velocity.y() * m_depthSign > 0) {return;}
				xyVector spin = new xyVector(ball.m_spin);
				spin.scale(1, 0);
				ball.m_velocity.add(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.scale(1, -1);
				return;
			}

			xyVector rotatedPosition = new xyVector(ball.m_position);

			if (rotatedPosition.x() < (left+right)/2)
			{
				if (ball.bounce(m_corner1))
				{
					return;
				}
				rotatedPosition.subtract(m_end1);
				rotatedPosition.scale(1, m_depthSign);
				rotatedPosition.rotate45();
				if (rotatedPosition.y() > r) {return;}
				xyVector v = new xyVector(ball.m_velocity);
				v.scale(1, m_depthSign);
				v.rotate45();
				if (v.y() > 0) {return;}
				ball.m_velocity.mirror45();
				ball.m_velocity.scale(m_depthSign, m_depthSign);
				xyVector spin = new xyVector(m_end1);
				spin.subtract(m_corner1);
				spin = ball.m_spin.resolve(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.add(spin);
			}
			else
			{
				if (ball.bounce(m_corner2))
				{
					return;
				}
				rotatedPosition.subtract(m_end2);
				rotatedPosition.scale(-1, m_depthSign);
				rotatedPosition.rotate45();
				if (rotatedPosition.y() > r) {return;}
				xyVector v = new xyVector(ball.m_velocity);
				v.scale(-1, m_depthSign);
				v.rotate45();
				if (v.y() > 0) {return;}
				ball.m_velocity.mirror45();
				ball.m_velocity.scale(-m_depthSign, -m_depthSign);
				xyVector spin = new xyVector(m_end2);
				spin.subtract(m_corner2);
				spin = ball.m_spin.resolve(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.add(spin);
			}
			
		}
		else
		{
			if (((ball.m_position.x() - m_corner1.x()) * m_depthSign) > r) {return;}
			top = (int)m_end1.y() - r;
			if (ball.m_position.y() < top) {return;}
			bottom = (int)m_end2.y() + r;
			if (ball.m_position.y() > bottom) {return;}
			top += m_depth + r;
			bottom -= m_depth + r;
			if ((ball.m_position.y() > top) && (ball.m_position.y() < bottom))
			{
				if (ball.m_velocity.x() * m_depthSign > 0) {return;}
				xyVector spin = new xyVector(ball.m_spin);
				spin.scale(0, 1);
				ball.m_velocity.add(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.scale(-1, 1);
				return;
			}

			xyVector rotatedPosition = new xyVector(ball.m_position);

			if (rotatedPosition.y() < (top+bottom)/2)
			{
				if (ball.bounce(m_corner1))
				{
					return;
				}
				rotatedPosition.subtract(m_end1);
				rotatedPosition.scale(m_depthSign, -1);
				rotatedPosition.rotate45();
				if (rotatedPosition.x() > r) {return;}
				xyVector v = new xyVector(ball.m_velocity);
				v.scale(-m_depthSign, -1);
				v.rotate45();
				if (v.y() > 0) {return;}
				ball.m_velocity.mirror45();
				ball.m_velocity.scale(m_depthSign, m_depthSign);
				xyVector spin = new xyVector(m_end1);
				spin.subtract(m_corner1);
				spin = ball.m_spin.resolve(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.add(spin);
			}
			else
			{
				if (ball.bounce(m_corner2))
				{
					return;
				}
				rotatedPosition.subtract(m_end2);
				rotatedPosition.scale(m_depthSign, 1);
				rotatedPosition.rotate45();
				if (rotatedPosition.x() > r) {return;}
				xyVector v = new xyVector(ball.m_velocity);
				v.scale(-m_depthSign, 1);
				v.rotate45();
				if (v.y() > 0) {return;}
				ball.m_velocity.mirror45();
				ball.m_velocity.scale(-m_depthSign, -m_depthSign);
				xyVector spin = new xyVector(m_end2);
				spin.subtract(m_corner2);
				spin = ball.m_spin.resolve(spin);
				ball.m_spin.subtract(spin);
				ball.m_velocity.add(spin);
			}
		}
	}

	void paint (Graphics g)
	{
		g.setColor(Color.black);
		g.drawLine((int)m_end1.x(), (int)m_end1.y(), (int)m_corner1.x(), (int)m_corner1.y());
		g.drawLine((int)m_corner1.x(), (int)m_corner1.y(), (int)m_corner2.x(), (int)m_corner2.y());
		g.drawLine((int)m_corner2.x(), (int)m_corner2.y(), (int)m_end2.x(), (int)m_end2.y());
	}
}

