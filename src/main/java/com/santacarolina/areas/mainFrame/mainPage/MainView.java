package com.santacarolina.areas.mainFrame.mainPage;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.santacarolina.areas.homePage.HomePage;
import com.santacarolina.areas.mainFrame.common.MainPaneView;
import com.santacarolina.updater.AppVersion;
import com.santacarolina.util.MenuDecorator;

import net.miginfocom.swing.MigLayout;

public class MainView implements PropertyChangeListener {

    private JFrame frame;
    private Container pane;
    private JPanel centerPane;
    private SideMenu sideMenu;
    private JPanel controlPane;
    private JPanel contentPane;

    private JButton updateButton;
    private JButton logoutButton;
    private JButton userInfoButton;
    
    public MainView() { initComponents(); }

    private void initComponents() {
        frame = new JFrame("Gerenciamento de Finanças - v" + AppVersion.current());
        FlatSVGIcon mainIcon = new FlatSVGIcon("icon/main_icon.svg");
        List<Image> icons = List.of(
                mainIcon.derive(16, 16).getImage(),
                mainIcon.derive(24, 24).getImage(),
                mainIcon.derive(32, 32).getImage(),
                mainIcon.derive(48, 48).getImage(),
                mainIcon.derive(64, 64).getImage(),
                mainIcon.derive(128, 128).getImage()
        );
        frame.setIconImages(icons);

        updateButton = new JButton(new FlatSVGIcon("icon/download_icon.svg"));
        updateButton.setToolTipText("Verificar atualizações (v" + AppVersion.current() + ")");
        MenuDecorator.paintControlButton(updateButton);

        logoutButton = new JButton(new FlatSVGIcon("icon/login_icon.svg"));
        MenuDecorator.paintControlButton(logoutButton);

        userInfoButton = new JButton(new FlatSVGIcon("icon/contato_icon.svg"));
        MenuDecorator.paintControlButton(userInfoButton);

        controlPane = new JPanel(new MigLayout("insets 10, al trailing"));
        controlPane.add(updateButton);
        controlPane.add(logoutButton);
        controlPane.add(userInfoButton);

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
        MenuDecorator.paintControlButton(updateButton);
        MenuDecorator.paintControlButton(logoutButton);
        MenuDecorator.paintControlButton(userInfoButton);
    }

    public JFrame getFrame() { return frame; }
    public SideMenu getSideMenu() { return sideMenu; }
    public JPanel getCenterPane() { return centerPane; }

    public JButton getUpdateButton() { return updateButton; }
    public JButton getLogoutButton() { return logoutButton; }
    public JButton getUserInfoButton() { return userInfoButton; }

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
            MainPaneView view = (MainPaneView) evt.getNewValue();
            if (view == null || view.getPane() == null) return;
            centerPane.remove(contentPane);
            contentPane = view.getPane();
            centerPane.add(contentPane, BorderLayout.CENTER);
            frame.revalidate();
            frame.repaint();
            view.formatColumns();
        } else if (evt.getPropertyName().equals(MainFrameModel.HOME_PAGE)) {
            JPanel homePanel = HomePage.getMainPanel();
            centerPane.remove(contentPane);
            contentPane = homePanel != null ? homePanel : createHomeFallbackPanel();
            centerPane.add(contentPane, BorderLayout.CENTER);
            frame.revalidate();
            frame.repaint();
        }
    }

    private JPanel createHomeFallbackPanel() {
        JPanel fallback = new JPanel(new MigLayout("insets 30, wrap 1, al center center"));
        fallback.add(new JLabel("Não foi possível carregar os dados do painel inicial."), "al center");
        JButton retryButton = new JButton("Tentar novamente");
        retryButton.addActionListener(e -> MainFrameModel.setHomePage());
        fallback.add(retryButton, "al center, gaptop 10");
        return fallback;
    }

}
