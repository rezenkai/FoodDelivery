package com.fooddelivery.application;

public class LoadDeliveriesTask implements Runnable {

    private final Runnable loadAction;

    public LoadDeliveriesTask(Runnable loadAction) {
        this.loadAction = loadAction;
    }

    @Override
    public void run() {
        System.out.println(
                "Загрузка выполняется в потоке: " +
                        Thread.currentThread().getName()
        );

        loadAction.run();
    }
}
