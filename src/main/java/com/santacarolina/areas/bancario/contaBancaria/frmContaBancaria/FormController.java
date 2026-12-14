package com.santacarolina.areas.bancario.contaBancaria.frmContaBancaria;

import java.awt.EventQueue;

import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.jdesktop.swingx.combobox.ListComboBoxModel;

import com.santacarolina.areas.bancario.banco.frmBanco.BancoForm;
import com.santacarolina.dao.BancoDAO;
import com.santacarolina.dao.ContaDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.exceptions.SaveFailException;
import com.santacarolina.interfaces.AfterUpdateListener;
import com.santacarolina.interfaces.Controller;
import com.santacarolina.model.Banco;
import com.santacarolina.util.CustomErrorThrower;
import com.santacarolina.util.OptionDialog;
import com.santacarolina.util.ViewInvoker;

@SuppressWarnings("unchecked")
public class FormController implements Controller {

    private FormView view;
    private FormModel model;

    public FormController(FormView view, FormModel model) throws FetchFailException {
        this.view = view;
        this.model = model;
        initComponents();
    }

    private void initComponents() throws FetchFailException {
        view.getBancoComboBox().setModel(new ListComboBoxModel<>(new BancoDAO().findAll()));
        view.getBancoComboBox().addActionListener(e -> bancoComboBox_afterUpdate());
        view.getAgenciaTextField().addFocusListener((AfterUpdateListener) e -> agenciaTextField_afterUpdate());
        view.getNumeroContaTextField().addFocusListener((AfterUpdateListener) e -> numeroContaTextField_afterUpdate());
        view.getApelidoContaTextField().addFocusListener((AfterUpdateListener) e -> apelidoContaTextField_afterUpdate());
        view.getAbreviacaoText().addFocusListener((AfterUpdateListener) e -> abreviacaoText_afterUpdate());
        view.getAddConta().addActionListener(e -> addConta_onClick());
        view.getAddBanco().addActionListener(e -> addBanco_onClick());
        view.getCaminhoExtratosField().addFocusListener((AfterUpdateListener) e -> caminhoExtratosField_onLostFocus());
        view.getCaminhoExtratosButton().addActionListener(e -> caminhoExtratosButton_onClick());
    }

    private void caminhoExtratosButton_onClick() {
        EventQueue.invokeLater(() -> {
            Display display = new Display();
            Shell shell = new Shell(display);
            DirectoryDialog directoryDialog = new DirectoryDialog(shell);
            directoryDialog.setText("Selecionar Pasta de Extratos");
            directoryDialog.openDialog().ifPresent(p -> model.setCaminhoExtratos(p));
            shell.close();
            display.close();
        });
    }

    private void caminhoExtratosField_onLostFocus() { model.setCaminhoExtratos(view.getCaminhoExtratosField().getText()); }

    private void addBanco_onClick() {
        EventQueue.invokeLater(() -> {
            BancoForm.openNew();
            try {
                view.getBancoComboBox().setModel(new ListComboBoxModel<>(new BancoDAO().findAll()));
            } catch (FetchFailException e) {
                CustomErrorThrower.throwError(e);
            }
        });
    }

    private void bancoComboBox_afterUpdate() {
        Banco banco = (Banco) view.getBancoComboBox().getSelectedItem();
        model.setBanco(banco);
    }

    private void agenciaTextField_afterUpdate() { model.setAgencia(view.getAgenciaTextField().getText()); }
    private void numeroContaTextField_afterUpdate() { model.setNumeroConta(view.getNumeroContaTextField().getText()); }
    private void abreviacaoText_afterUpdate() { model.setAbreviacao(view.getAbreviacaoText().getText()); }
    private void apelidoContaTextField_afterUpdate() { model.setApelidoConta(view.getApelidoContaTextField().getText()); }

    private void addConta_onClick() {
        try {
            if (!ContaValidator.validate(model)) return;
            new ContaDAO().save(model.getContaBancaria());
            OptionDialog.showSuccessSaveMessage();
            view.getDialog().dispose();
        } catch (SaveFailException | FetchFailException e) {
            CustomErrorThrower.throwError(e);
        }
    }

    @Override
    public void showView() { ViewInvoker.showView(view.getDialog()); }

}
