//******************************************************************************
//
// javaTest.java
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



public class javaTest extends Applet implements Runnable
{
	Thread m_theThread = null;
	int m_fps = 30;
	static boolean m_bRepaintAll = true;
	private Dimension m_dimWin = new Dimension(0,0);

	public void update(Graphics g)
	{
		Dimension dim = size();
		if (dim.width > m_dimWin.width
			|| dim.height > m_dimWin.height)
		{
			m_bRepaintAll = true;
			m_dimWin = new Dimension(dim.width, dim.height);
		}

		if (m_bRepaintAll)
		{
			paint(g);
		}
		else
		{
			m_theTable.paint(g);
		}
	}

	private static poolTable m_theTable = null;

	
	public boolean mouseDrag(Event e, int x, int y)
	{
		m_theTable.m_cue.drag(x,y);
		return true;
	}

	public boolean mouseUp(Event e, int x, int y)
	{
		m_theTable.store();
		m_theTable.m_cue.release(x,y);
		return true;
	}

	public boolean mouseDown(Event e, int x, int y)
	{
		m_theTable.m_cue.activate(x,y);
		return true;
	}

	public boolean keyDown(Event e, int key)
	{
		m_theTable.restore();
		m_bRepaintAll = true;
		return true;
	}

	// javaTest Class Constructor
	//--------------------------------------------------------------------------
	public javaTest()
	{
		// TODO: Add constructor code here
	}

	// APPLET INFO SUPPORT:
	//		The getAppletInfo() method returns a string describing the applet's
	// author, copyright date, or miscellaneous information.
    //--------------------------------------------------------------------------
	public String getAppletInfo()
	{
		return "Name: javaTest\r\n" +
		       "Author: Dave Whipp\r\n" +
		       "Created with Microsoft Visual J++ Version 1.1";
	}


	// The init() method is called by the AWT when an applet is first loaded or
	// reloaded.  Override this method to perform whatever initialization your
	// applet needs, such as initializing data structures, loading images or
	// fonts, creating frame windows, setting the layout manager, or adding UI
	// components.
    //--------------------------------------------------------------------------
	public void init()
	{
        // If you use a ResourceWizard-generated "control creator" class to
        // arrange controls in your applet, you may want to call its
        // CreateControls() method from within this method. Remove the following
        // call to setSize() before adding the call to CreateControls();
        // CreateControls() does its own resizing.
        //----------------------------------------------------------------------
    	setSize(800, 400);

		// TODO: Place additional initialization code here

		reset();
	}

	static void reset()
	{
		m_theTable = new poolTable(800, 400);
	}

	// Place additional applet clean up code here.  destroy() is called when
	// when you applet is terminating and being unloaded.
	//-------------------------------------------------------------------------
	public void destroy()
	{
		// TODO: Place applet cleanup code here
	}

	// javaTest Paint Handler
	//--------------------------------------------------------------------------
	public void paint(Graphics g)
	{
		if (m_theTable != null)
		{
			m_theTable.paintAll(g);
		}
		m_bRepaintAll = false;

	}

	//		The start() method is called when the page containing the applet
	// first appears on the screen. The AppletWizard's initial implementation
	// of this method starts execution of the applet's thread.
	//--------------------------------------------------------------------------
	public void start()
	{
		if (m_theThread == null)
		{
			m_theThread = new Thread(this);
			m_theThread.start();
		}
	}
	
	//		The stop() method is called when the page containing the applet is
	// no longer on the screen. The AppletWizard's initial implementation of
	// this method stops execution of the applet's thread.
	//--------------------------------------------------------------------------
	public void stop()
	{
		if (m_theThread != null)
		{
			m_theThread.stop();
			m_theThread = null;
		}
	}

	public void run()
	{
		int nSleepTime = 1000 / m_fps;
		int nIterationsPerFrame = 800 / m_fps;
		while (true)
		{
			try
			{
				for (int t = 0; t<nIterationsPerFrame; t++)
				{
					m_theTable.Animate();
				}
				repaint();
				Thread.sleep(nSleepTime);
			}
			catch (InterruptedException e)
			{
				stop();
			}
		}
	}
}

