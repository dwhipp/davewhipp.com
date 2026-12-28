//******************************************************************************
//
// xyVector.java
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

class xyVector
{
	double m_x;
	double m_y;

	public xyVector(xyVector v)
	{
		m_x = v.m_x;
		m_y = v.m_y;
	}

	public xyVector(Point p)
	{
		m_x = p.x;
		m_y = p.y;
	}

	public xyVector(double x, double y)
	{
		m_x = x;
		m_y = y;
	}

	public boolean isEqualTo(xyVector v)
	{
		return m_x==v.m_x && m_y==v.m_y;
	}

	public double x() {return m_x;}
	public double y() {return m_y;}

	public void scale(double scale_x, double scale_y)
	{
		m_x *= scale_x;
		m_y *= scale_y;
	}

	public void scale(double s)
	{
		m_x *= s;
		m_y *= s;
	}

	static final double one_over_root_two = Math.sqrt(0.5);
	public void rotate45()
	{
		double a;
		double b;
		a = m_y + m_x;
		b = m_y - m_x;
		m_x = a * one_over_root_two;
		m_y = b * one_over_root_two;
	}

	public void rotate90()
	{
		double a = m_x;
		m_x = -m_y;
		m_y = a;
	}

	public void mirror45()
	{
		double a = m_x;
		m_x = m_y;
		m_y = a;
	}

	public void add(xyVector v)
	{
		m_x += v.m_x;
		m_y += v.m_y;
	}

	public void add(double a, double b)
	{
		m_x += a;
		m_y += b;
	}


	public void subtract(xyVector v)
	{
		m_x -= v.m_x;
		m_y -= v.m_y;
	}

	public void subtract(double a, double b)
	{
		m_x -= a;
		m_y -= b;
	}

	public double magnitude()
	{
		return Math.sqrt((m_x*m_x) + (m_y*m_y));
	}

	public double angle()
	{
		return Math.atan2(m_x, m_y);
	}

	public xyVector unit()
	{
		if (magnitude() == 0)
		{
			return new xyVector(0,0);
		}
		else
		{
			xyVector u = new xyVector(this);
			u.scale(1.0/magnitude());
			return u;
		}
	}

	public xyVector resolve (xyVector v)
	{
		xyVector result = v.unit();
		result.scale(magnitude() * Math.cos(angle() - v.angle()));
		return result;
	}
}

