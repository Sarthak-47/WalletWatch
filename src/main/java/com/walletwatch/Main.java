package com.walletwatch;

import com.walletwatch.controller.UIController;

/** Entry point to launch WalletWatch GUI (mock mode, no DB). */
public class Main {
    public static void main(String[] args) {
    UIController controller = new UIController();
    controller.show();
    }
}


