package com.santacarolina.areas.mainFrame.mainPage;

import java.awt.BorderLayout;
import java.awt.Container;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.areas.homePage.HomePage;
import com.santacarolina.areas.mainFrame.common.MainPaneView;
import com.santacarolina.util.MenuDecorator;

import net.miginfocom.swing.MigLayout;

public class MainView implements PropertyChangeListener {

    private JFrame frame;
    private Container pane;
    private JPanel centerPane;
    private SideMenu sideMenu;
    private JPanel controlPane;
    private JPanel contentPane;

    private JButton closeButton;
    private JButton minimizeButton;
    private JButton logoutButton;
    private JButton userInfoButton;
    
    public MainView() { initComponents(); }

    private void initComponents() {
        frame = new JFrame("Gerenciamento de Finanças");
        frame.setIconImage(new FlatSVGIcon("icon/main_icon.svg").getImage());

        closeButton = new JButton(new FlatSVGIcon("icon/close_icon.svg"));
        MenuDecorator.paintControlButton(closeButton);

        minimizeButton = new JButton(new FlatSVGIcon("icon/minimize_icon.svg"));
        MenuDecorator.paintControlButton(minimizeButton);

        logoutButton = new JButton(new FlatSVGIcon("icon/login_icon.svg"));
        MenuDecorator.paintControlButton(logoutButton);

        userInfoButton = new JButton(new FlatSVGIcon("icon/contato_icon.svg"));
        MenuDecorator.paintControlButton(userInfoButton);

        controlPane = new JPanel(new MigLayout("insets 10, gap 10", "[grow][grow, al trailing]"));
        controlPane.add(logoutButton, "split 2");
        controlPane.add(userInfoButton);
        controlPane.add(closeButton, "split 2");
        controlPane.add(minimizeButton);

        paintControlPane();

        contentPane = new JPanel();

        centerPane = new JPanel(new BorderLayout());
        centerPane.add(controlPane, BorderLayout.NORTH);
        centerPane.add(contentPane, BorderLayout.CENTER);

        sideMenu = new SideMenu();
        pane = frame.getContentPane();
        pane.setLayout(new BorderLayout());
        pane.add(sideMenu.getPane(), BorderLayout.WEST);
        pane.add(centerPane, BorderLayout.CENTER);
    }

    public void paintControlPane() { 
        MenuDecorator.paintControlPanel(controlPane);
        MenuDecorator.paintControlButton(closeButton);
        MenuDecorator.paintControlButton(minimizeButton);
        MenuDecorator.paintControlButton(logoutButton);
        MenuDecorator.paintControlButton(userInfoButton);
    }

    public JFrame getFrame() { return frame; }
    public SideMenu getSideMenu() { return sideMenu; }
    public JPanel getCenterPane() { return centerPane; }

    public JButton getLogoutButton() { return logoutButton; }
    public JButton getUserInfoButton() { return userInfoButton; }
    public JButton getCloseButton() { return closeButton; }
    public JButton getMinimizeButton() { return minimizeButton; }

    public JButton getChangeMode() { return sideMenu.getChangeMode(); }
    
    public JButton getHomeButton() { return sideMenu.getHomeButton(); }
    
    public JButton getNfeButton() { return sideMenu.getNfeButton(); }
    public JButton getNewDocButton() { return sideMenu.getNewDocButton(); }
    public JButton getDocButton() { return sideMenu.getDocButton(); }
    public JButton getDupPagaButton() { return sideMenu.getDupPagaButton(); }
    public JButton getDupNaoPagaButton() { return sideMenu.getDupNaoPagaButton(); }
    public JButton getProdButton() { return sideMenu.getProdButton(); }
    public JButton getRelatorioButton() { return sideMenu.getRelatorioButton(); }

    public JButton getAddBanco() { return sideMenu.getAddBanco(); }
    public JButton getManageBancos() { return sideMenu.getManageBancos(); }
    public JButton getConciliacaoButton() { return sideMenu.getAddConciliacaoButton(); }
    public JButton getManageConciliacaoButton() { return sideMenu.getManageConciliacaoButton(); }
    public JButton getManageContaBancariaButton() { return sideMenu.getManageContaBancariaButton(); }
    public JButton getAddContaBancariaButton() { return sideMenu.getAddContaBancariaButton(); }
    public JButton getExtratosButton() { return sideMenu.getExtratosButton(); }

    public JButton getAddContatoButton() { return sideMenu.getAddContatoButton(); }
    public JButton getManageContatoButton() { return sideMenu.getManageContatoButton(); }
    public JButton getAddDadoButton() { return sideMenu.getAddDadoButton(); }
    public JButton getManageDadoButton() { return sideMenu.getManageDadoButton(); }
    public JButton getAddChavePixButton() { return sideMenu.getAddChavePix(); }
    public JButton getManageChavePixButton() { return sideMenu.getManageChavePix(); }

    public JButton getAddPastaButton() { return sideMenu.getAddPastaButton(); }
    public JButton getManagePastaButton() { return sideMenu.getManagePastaButton(); }

    public JButton getManageClassificacaoButton() { return sideMenu.getManageClassificacaoButton(); }
    public JButton getAddCategoriaButton() { return sideMenu.getAddCategoriaButton(); }
    public JButton getManageCategoriaButton() { return sideMenu.getManageCategoriaButton(); }
    public JButton getAddClassificacaoButton() { return sideMenu.getAddClassificacaoButton(); }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(MainFrameModel.CENTER_PANEL)) {
            centerPane.remove(contentPane);
            MainPaneView view = (MainPaneView) evt.getNewValue();
            contentPane = view.getPane();
            centerPane.add(contentPane, BorderLayout.CENTER);
            frame.revalidate();
            view.formatColumns();
        } else if (evt.getPropertyName().equals(MainFrameModel.HOME_PAGE)) {
            centerPane.remove(contentPane);
            contentPane = HomePage.getMainPanel();
            centerPane.add(contentPane, BorderLayout.CENTER);
            frame.revalidate();
        }
    }

}
