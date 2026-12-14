package com.santacarolina.areas.mainFrame.mainPage;

import java.awt.Color;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JRootPane;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.santacarolina.areas.bancario.banco.frmBanco.BancoForm;
import com.santacarolina.areas.bancario.banco.frmManageBanco.ManageBancoForm;
import com.santacarolina.areas.bancario.conciliacao.frmConciliacao.ConciliacaoForm;
import com.santacarolina.areas.bancario.conciliacao.frmManageConciliados.ManageConciliadosForm;
import com.santacarolina.areas.bancario.contaBancaria.frmContaBancaria.ContaForm;
import com.santacarolina.areas.bancario.contaBancaria.frmManageContaBancaria.ManageContaForm;
import com.santacarolina.areas.bancario.dadoBancario.frmDado.DadoForm;
import com.santacarolina.areas.bancario.dadoBancario.frmManageDado.ManageDadoForm;
import com.santacarolina.areas.bancario.extrato.pgExtrato.ExtratoPane;
import com.santacarolina.areas.bancario.pix.frmManagePix.ManagePixForm;
import com.santacarolina.areas.bancario.pix.frmPix.PixForm;
import com.santacarolina.areas.categoria.frmCategoria.CategoriaForm;
import com.santacarolina.areas.categoria.frmManageCategoria.ManageCategoriaForm;
import com.santacarolina.areas.classificacao.frmClassificacao.ClassificacacaoForm;
import com.santacarolina.areas.classificacao.frmManageClassificacao.ManageClassificacaoForm;
import com.santacarolina.areas.contato.common.ContatoForm;
import com.santacarolina.areas.contato.frmManageContato.ManageContatoForm;
import com.santacarolina.areas.documentos.frmDoc.DocForm;
import com.santacarolina.areas.documentos.frmImportNFe.ImportNFeForm;
import com.santacarolina.areas.documentos.pgDocumentos.DocumentosPage;
import com.santacarolina.areas.duplicatas.pgDuplicatasNaoPagas.DupNaoPagaPane;
import com.santacarolina.areas.duplicatas.pgDuplicatasPagas.DupPagaPane;
import com.santacarolina.areas.homePage.HomePageModel;
import com.santacarolina.areas.pastaContabil.frmManagePasta.ManagePastaForm;
import com.santacarolina.areas.pastaContabil.frmPastaContabil.PastaContabilForm;
import com.santacarolina.areas.pgProdutos.ProdPane;
import com.santacarolina.areas.relatorio.RelatorioForm;
import com.santacarolina.areas.user.login.LoginForm;
import com.santacarolina.areas.user.profile.passwordConfirmation.ProfilePasswordForm;
import com.santacarolina.interfaces.Controller;
import com.santacarolina.updater.UpdateCoordinator;
import com.santacarolina.util.AppIcon;
import com.santacarolina.util.MenuDecorator;
import com.santacarolina.util.ViewInvoker;

public class MainFrameController implements Controller {

    private MainView view;

    public MainFrameController(MainView view) {
        this.view = view;
        initComponents();
    }

    private void initComponents() {
        view.getUpdateButton().addActionListener(e -> UpdateCoordinator.checkManuallyAsync());
        view.getLogoutButton().addActionListener(e -> logoutButton_onClick());
        view.getUserInfoButton().addActionListener(e -> userInfoButton_onClick());

        view.getChangeMode().addActionListener(e -> changeMode_onClick());

        view.getHomeButton().addActionListener(e -> homeButton_onClick());

        view.getNfeButton().addActionListener(e -> nfeButton_onClick());
        view.getNewDocButton().addActionListener(e -> newDocButton_onClick());
        view.getDocButton().addActionListener(e -> docButton_onClick());
        view.getDupPagaButton().addActionListener(e -> dupPagaButton_onClick());
        view.getDupNaoPagaButton().addActionListener(e -> dupNaoPagaButton_onClick());
        view.getProdButton().addActionListener(e -> prodButton_onClick());
        view.getRelatorioButton().addActionListener(e -> relatorioButton_onClick());

        view.getAddBanco().addActionListener(e -> addBanco_onClick());
        view.getManageBancos().addActionListener(e -> manageBancos_onClick());
        view.getExtratosButton().addActionListener(e -> extratosButton_onClick());
        view.getManageConciliacaoButton().addActionListener(e -> manageConciliacao_onClick());
        view.getConciliacaoButton().addActionListener(e -> conciliacaoButton_onClick());
        view.getAddContaBancariaButton().addActionListener(e -> addContaBancaria_onClick());
        view.getManageContaBancariaButton().addActionListener(e -> manageContaBancaria_onClick());

        view.getManageContatoButton().addActionListener(e -> manageContatoButton_onClick());
        view.getAddContatoButton().addActionListener(e -> addContatoButton_onClick());
        view.getAddDadoButton().addActionListener(e -> addDadoButton_onClick());
        view.getManageDadoButton().addActionListener(e -> manageDadoButton_onClick());
        view.getAddChavePixButton().addActionListener(e -> addChavePixButton_onClick());
        view.getManageChavePixButton().addActionListener(e -> manageChavePixButton_onClick());

        view.getAddPastaButton().addActionListener(e -> addPastaButton_onClick());
        view.getManagePastaButton().addActionListener(e -> managePastaButton_onClick());

        view.getAddCategoriaButton().addActionListener(e -> addCategoriaButton_onClick());
        view.getManageCategoriaButton().addActionListener(e -> manageCategoriaButton_onClick());
        view.getAddClassificacaoButton().addActionListener(e -> addClassificacaoButton_onClick());
        view.getManageClassificacaoButton().addActionListener(e -> manageClassificaoButton_onClick());
    }

    private void userInfoButton_onClick() { ProfilePasswordForm.open(); }

    private void logoutButton_onClick() {
        HomePageModel.setPastaContabil(null);
        view.getFrame().dispose();
        LoginForm.open();
    }

    private void changeMode_onClick() {
        JRootPane rootPane = view.getFrame().getRootPane();
        String changeIcon;

        boolean customDecorations = JFrame.isDefaultLookAndFeelDecorated();
        if (FlatLaf.isLafDark()) {
            FlatLightLaf.setup();
            if (customDecorations) {
                rootPane.putClientProperty("JRootPane.titleBarBackground", Color.WHITE);
                rootPane.putClientProperty("JRootPane.titleBarForeground", Color.BLACK);
            }
            changeIcon = "icon/dark_icon.svg";
        } else {
            FlatDarkLaf.setup();
            if (customDecorations) {
                rootPane.putClientProperty("JRootPane.titleBarBackground", Color.DARK_GRAY);
                rootPane.putClientProperty("JRootPane.titleBarForeground", Color.WHITE);
            }
            changeIcon = "icon/light_icon.svg";
        }

        MenuDecorator.setColors();
        AppIcon.setColors();

        FlatLaf.updateUI();
        view.getChangeMode().setIcon(AppIcon.paintIcon(changeIcon));
        view.paintControlPane();
        view.getSideMenu().changeColors();
        view.getSideMenu().revalidate();
        refreshMainPane();
    }

    private void homeButton_onClick() { MainFrameModel.setHomePage(); }

    private void refreshMainPane() {
        if (MainFrameModel.getOpener() != null) MainFrameModel.setCenterPanel(MainFrameModel.getOpener());
        else MainFrameModel.setHomePage();
    }

    private void nfeButton_onClick() { 
        EventQueue.invokeLater(() -> {
            ImportNFeForm.open();
            refreshMainPane();
        }); 
    }

    private void newDocButton_onClick() { 
        EventQueue.invokeLater(() -> {
            DocForm.openNew();
            refreshMainPane();
        }); 
    }

    private void docButton_onClick() { EventQueue.invokeLater(() -> MainFrameModel.setCenterPanel(new DocumentosPage())); }
    private void prodButton_onClick() { EventQueue.invokeLater(() -> MainFrameModel.setCenterPanel(new ProdPane())); }
    private void dupPagaButton_onClick() { EventQueue.invokeLater(() -> MainFrameModel.setCenterPanel(new DupPagaPane())); }
    private void dupNaoPagaButton_onClick() { EventQueue.invokeLater(() -> MainFrameModel.setCenterPanel(new DupNaoPagaPane())); }

    private void relatorioButton_onClick() { 
        EventQueue.invokeLater(() -> {
            RelatorioForm.open();
            refreshMainPane();
        }); 
    }

    //----------------------Controles de Informação Bancária
    
    private void manageBancos_onClick() {
        EventQueue.invokeLater(() -> {
            ManageBancoForm.open();
            refreshMainPane();
        }); 
    }

    private void addBanco_onClick() {
        EventQueue.invokeLater(() -> {
            BancoForm.openNew();
            refreshMainPane();
        }); 
    }

    private void extratosButton_onClick() { EventQueue.invokeLater(() -> MainFrameModel.setCenterPanel(new ExtratoPane())); }

    private void manageConciliacao_onClick() {
        EventQueue.invokeLater(() -> {
            ManageConciliadosForm.open();
            refreshMainPane();
        }); 
    }

    private void conciliacaoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ConciliacaoForm.open();
            refreshMainPane();
        }); 
    }

    private void addContaBancaria_onClick() {
        EventQueue.invokeLater(() -> {
            ContaForm.openNew();
            refreshMainPane();
        }); 
    }

    private void manageContaBancaria_onClick() {
        EventQueue.invokeLater(() -> {
            ManageContaForm.open();
            refreshMainPane();
        }); 
    }


    //----------------------Controles de Contato

    private void manageContatoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManageContatoForm.open();
            refreshMainPane();
        });   
    }

    private void addContatoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ContatoForm.openNew();
            refreshMainPane();
        }); 
    }

    private void addDadoButton_onClick() {
        EventQueue.invokeLater(() -> {
            DadoForm.openNew();
            refreshMainPane();
        }); 
    }

    private void manageDadoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManageDadoForm.open();
            refreshMainPane();
        }); 
    }

    private void manageChavePixButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManagePixForm.open();
            refreshMainPane();
        }); 
    }

    private void addChavePixButton_onClick() {
        EventQueue.invokeLater(() -> {
            PixForm.openNew();
            refreshMainPane();
        }); 
    }


    //------------------------------------Controles de Pastas

    private void addPastaButton_onClick() {
        EventQueue.invokeLater(() -> {
            PastaContabilForm.openNew();
            refreshMainPane();
        }); 
    }

    private void managePastaButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManagePastaForm.open();
            refreshMainPane();
        }); 
    }


    //------------------------------------Controles de Classificações Contábeis

    private void addCategoriaButton_onClick() {
        EventQueue.invokeLater(() -> {
            CategoriaForm.openNew();
            refreshMainPane();
        }); 
    }

    private void manageCategoriaButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManageCategoriaForm.open();
            refreshMainPane();
        }); 
    }

    private void addClassificacaoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ClassificacacaoForm.openNew();
            refreshMainPane();
        }); 
    }

    private void manageClassificaoButton_onClick() {
        EventQueue.invokeLater(() -> {
            ManageClassificacaoForm.open();
            refreshMainPane();
        }); 
    }


    @Override
    public void showView() { ViewInvoker.showFrame(view.getFrame()); }

}
