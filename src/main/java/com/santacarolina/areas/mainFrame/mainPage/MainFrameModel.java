package com.santacarolina.areas.mainFrame.mainPage;

import java.beans.PropertyChangeListener;

import com.santacarolina.interfaces.Opener;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.util.PropertyFirer;

public class MainFrameModel implements ViewUpdater {

    public static final String HOME_PAGE = "homePage";
    public static final String CENTER_PANEL = "centerPanel";
    public static final String DUPLICATAS = "dups";
    public static final String PRODUTOS = "prods";
    public static final String BANCARIAS = "bancarias";

    private static PropertyFirer ps;
    private static Opener opener;

    public MainFrameModel() { MainFrameModel.ps = new PropertyFirer(this); }

    public static void setCenterPanel(Opener opener) { 
        MainFrameModel.opener = opener;
        ps.firePropertyChange(CENTER_PANEL, opener.open()); 
    }

    public static void setHomePage() { 
        opener = null;
        ps.firePropertyChange(HOME_PAGE, null); 
    }

    public static Opener getOpener() { return opener; }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { ps.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() { ps.firePropertyChange(HOME_PAGE, null); }

}
