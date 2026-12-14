package com.santacarolina.util.OfxTransformer;

import java.time.LocalDate;
import java.time.ZoneId;

import com.santacarolina.exceptions.OFXTransformerException;
import com.santacarolina.model.Extrato;
import com.webcohesion.ofx4j.domain.data.common.Transaction;

public class SicrediTransformer implements OFXTransformer {
    @Override
    public Extrato getExtrato(Transaction transaction) throws OFXTransformerException {
        try {
            Extrato e = new Extrato();
            LocalDate localDate = transaction.getDatePosted().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            e.setDataTransacao(localDate);
            e.setCategoriaExtrato(transaction.getMemo());
            e.setDescricao(transaction.getReferenceNumber());
            e.setValor(transaction.getAmount());
            return e;
        } catch (Exception e) {
            throw new OFXTransformerException();
        }
    }
}
