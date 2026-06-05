package com.pos.util;

import com.pos.model.TransactionItem;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class ReceiptPrinter {
    public static void showReceipt(String operator, String transactionNumber, String paymentMethod, java.util.List<TransactionItem> items, double cash, double change) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("╔══════════════════════════════════════╗\n");
        receipt.append("║       💎 POS HARDWARE SYSTEM         ║\n");
        receipt.append("║         OFFICIAL RECEIPT             ║\n");
        receipt.append("╠══════════════════════════════════════╣\n");
        receipt.append(String.format("  Transaction : %s\n", transactionNumber));
        receipt.append(String.format("  Operator    : %s\n", operator));
        receipt.append(String.format("  Payment     : %s\n", paymentMethod));
        receipt.append(String.format("  Date        : %s\n", java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        receipt.append("╠══════════════════════════════════════╣\n");
        receipt.append(String.format("  %-20s %4s %10s\n", "Item", "Qty", "Subtotal"));
        receipt.append("  ------------------------------------\n");

        for (TransactionItem item : items) {
            receipt.append(String.format("  %-20s %4d ₱%,9.2f\n", truncate(item.getProductName(), 20), item.getQuantity(), item.getSubtotal()));
        }

        receipt.append("╠══════════════════════════════════════╣\n");
        double total = items.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        receipt.append(String.format("  SUBTOTAL : ₱%,.2f\n", total));
        receipt.append(String.format("  PAYMENT  : %s\n", paymentMethod));
        receipt.append(String.format("  CASH     : ₱%,.2f\n", cash));
        receipt.append(String.format("  CHANGE   : ₱%,.2f\n", change));
        receipt.append("╠══════════════════════════════════════╣\n");
        receipt.append("║   Thank you for your purchase! Visit us again.   ║\n");
        receipt.append("╚══════════════════════════════════════╝");

        TextArea receiptArea = new TextArea(receipt.toString());
        receiptArea.setEditable(false);
        receiptArea.setWrapText(false);
        receiptArea.setPrefHeight(560);
        receiptArea.setStyle(
                "-fx-font-family: 'Consolas';" +
                "-fx-font-size: 13px;" +
                "-fx-control-inner-background: #0B132B;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-border-color: #2D4EA2;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;"
        );

        Button closeBtn = new Button("Close Receipt");
        closeBtn.setStyle("-fx-background-color: #3A86FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 8; -fx-cursor: hand;");

        VBox box = new VBox(15, receiptArea, closeBtn);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #1C2541;");

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Receipt");
        dialog.setScene(new Scene(box, 500, 700));
        dialog.setResizable(false);
        dialog.centerOnScreen();

        closeBtn.setOnAction(e -> dialog.close());
        dialog.showAndWait();
    }

    private static String truncate(String value, int length) {
        if (value == null) return "";
        return value.length() <= length ? value : value.substring(0, length - 3) + "...";
    }
}
