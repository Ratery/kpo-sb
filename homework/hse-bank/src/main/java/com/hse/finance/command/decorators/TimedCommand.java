package com.hse.finance.command.decorators;

import com.hse.finance.command.Command;

public class TimedCommand implements Command {
    private final Command delegate;

    public TimedCommand(Command delegate) {
        this.delegate = delegate;
    }

    @Override
    public String name() {
        return delegate.name();
    }

    @Override
    public void execute() {
        long start = System.currentTimeMillis();
        delegate.execute();
        long end = System.currentTimeMillis();
        System.out.printf("Команда '%s' выполнена за %d мс%n", delegate.name(), (end - start));
    }
}
