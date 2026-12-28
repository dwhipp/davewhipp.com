//******************************************************************************
//
// poolBall.java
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


class poolBall 
{
	private int m_diameter;
	xyVector m_position;
	xyVector m_velocity;
	xyVector m_spin;
	private Color m_colour;
	private xyVector m_prevPosition; // position at which ball was last painted

	public int radius()
	{
		return m_diameter/2;
	}

	void impulse(xyVector v)
	{
		m_velocity.add(v);
	}

	void impulse(xyVector v, xyVector spin)
	{
		m_velocity.add(v);
		m_spin.add(spin);
	}

	poolBall(xyVector position, int radius, Color colour) 
	{
		m_position = new xyVector(position);
		m_diameter = radius*2;
		m_colour = colour;
		m_prevPosition = null;
		m_velocity = new xyVector(0,0);
		m_spin = new xyVector(0,0);
	}

	poolBall(poolBall ref) 
	{
		m_position = new xyVector(ref.m_position);
		m_diameter = ref.m_diameter;
		m_colour = ref.m_colour;
		m_prevPosition = ref.m_prevPosition;
		m_velocity = new xyVector(ref.m_velocity);
		m_spin = new xyVector(ref.m_spin);
	}

	void reset(poolBall ref) 
	{
		m_position = new xyVector(ref.m_position);
		m_diameter = ref.m_diameter;
		m_colour = ref.m_colour;
		m_prevPosition = ref.m_prevPosition;
		m_velocity = new xyVector(ref.m_velocity);
		m_spin = new xyVector(ref.m_spin);
	}

	final static double m_friction = (double)1/5000;

	boolean Move()
	{
		//if (m_velocity.magnitude() > 1)
		//{
		//	m_velocity = m_velocity.unit();
		//}

		boolean result = m_velocity.magnitude() > 0;
		m_position.add(m_velocity);

		xyVector relativeVelocity = new xyVector(m_velocity);
		relativeVelocity.subtract(m_spin);
		if (relativeVelocity.magnitude() > m_friction)
		{
			xyVector acceleration = relativeVelocity.unit();
			acceleration.scale(m_friction);
			m_velocity.subtract(acceleration);
			m_spin.add(acceleration);
		}
		else
		{
			m_velocity = m_spin;
		}


		if (m_spin.magnitude() < m_friction)
		{
			m_spin = new xyVector(0,0);
		}
		else
		{
			xyVector friction = m_spin.unit();
			friction.scale(m_friction/2);
			m_spin.subtract(friction);
		}

		if (m_velocity.magnitude() < m_friction)
		{
			m_velocity = new xyVector(0,0);
		}
		else
		{
			xyVector friction = m_velocity.unit();
			friction.scale(m_friction/2);
			m_velocity.subtract(friction);
		}

		return result;
	}

	boolean testCollision(xyVector p)
	{
		
		double dx = p.x() - m_position.x();
		double dy = p.y() - m_position.y();

		double separationSquared = dx*dx+dy*dy;
		double minSeparation = m_diameter/2;
		double minSeparationSquared = minSeparation * minSeparation;

		return separationSquared < minSeparationSquared;
	}

	
	boolean testCollision(poolBall other_ball)
	{
		
		double dx = other_ball.m_position.x() - m_position.x();
		double dy = other_ball.m_position.y() - m_position.y();

		double separationSquared = dx*dx+dy*dy;
		double minSeparation = (other_ball.m_diameter + m_diameter)/2;
		double minSeparationSquared = minSeparation * minSeparation;

		if (separationSquared < minSeparationSquared)
		{
			xyVector impact = new xyVector(m_position);
			impact.subtract(other_ball.m_position);
			impact = impact.unit();
			impact.scale(radius() + other_ball.radius());
			impact.add(other_ball.m_position);
			m_position = impact;
			return true;
		}
		else
		{
			return false;
		}
	}


	void Collide(poolBall other_ball)
	{
		xyVector impact = new xyVector(m_position);
		impact.subtract(other_ball.m_position);
		impact = impact.unit();
		double direction = impact.angle();

		double this_speed = m_velocity.magnitude();
		double other_speed = other_ball.m_velocity.magnitude();

		double this_angle = m_velocity.angle() - direction;
		double other_angle = other_ball.m_velocity.angle() + Math.PI - direction;

		this_speed *= Math.cos(this_angle);
		other_speed *= Math.cos(other_angle);

		impact.scale(-this_speed);

		m_velocity.add(impact);
		other_ball.m_velocity.subtract(impact);

		impact = impact.unit();
		impact.scale(-other_speed);

		m_velocity.add(impact);
		other_ball.m_velocity.subtract(impact);
	}

	boolean bounce (xyVector p)
	{
		xyVector impact = new xyVector(p);
		impact.subtract(m_position);
		if (impact.magnitude() > radius())
		{
			return false;
		}
		impact = impact.unit();
		double impact_direction = impact.angle();
		double motion_direction = m_velocity.angle();
		double speed = m_velocity.magnitude();
		double resolved_speed = speed * Math.cos(impact_direction - motion_direction);
		if (resolved_speed < 0)
		{
			return true;
		}
		xyVector spin = new xyVector(impact);
		spin.rotate90();
		spin = m_spin.resolve(spin);
		m_velocity.add(spin);
		m_spin.subtract(spin);
		impact.scale(resolved_speed*2);
		m_velocity.subtract(impact);
		return true;
	}

	void paint (Graphics g) 
	{
		if (m_prevPosition == null)
		{
			m_prevPosition = new xyVector(m_position);
		}
		else if (
			(int)m_prevPosition.x() != (int)m_position.x()
			|| (int)m_prevPosition.y() != (int)m_position.y()		
		)
		{
			if (m_prevPosition != null) 
			{
				g.setColor(Color.green);
				g.fillOval((int)m_prevPosition.x()-m_diameter/2, (int)m_prevPosition.y()-m_diameter/2, m_diameter, m_diameter);
			}
			m_prevPosition = new xyVector(m_position);
		}
		g.setColor(m_colour);
		g.fillOval((int)m_position.x()-m_diameter/2, (int)m_position.y()-m_diameter/2, m_diameter, m_diameter);
	}
}

