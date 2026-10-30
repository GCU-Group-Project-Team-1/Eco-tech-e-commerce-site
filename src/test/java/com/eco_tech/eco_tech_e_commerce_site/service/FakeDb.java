package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

// stands in for DBManager so the tests never touch a real database
final class FakeDb {

    record Call(String method, Object[] args) {
        String sql() {
            return args.length > 0 && args[0] instanceof String s ? s : "";
        }

        Object arg(int index) {
            return args[index];
        }
    }

    private final List<Call> calls = new ArrayList<>();
    private Function<Call, Object> responder = call -> null;

    // whatever the responder returns is what DBManager "returns"
    // returning null gives the normal default (0, empty list...)
    FakeDb respond(Function<Call, Object> responder) {
        this.responder = responder;
        return this;
    }

    List<Call> calls(String method) {
        return calls.stream().filter(c -> c.method().equals(method)).toList();
    }

    MockedStatic<DBManager> install() {
        return Mockito.mockStatic(DBManager.class, invocation -> {
            Call call = new Call(invocation.getMethod().getName(), invocation.getArguments());
            calls.add(call);
            Object result = responder.apply(call);
            return result != null ? result : Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }
}
