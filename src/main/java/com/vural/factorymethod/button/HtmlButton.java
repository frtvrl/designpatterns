package com.vural.factorymethod.button;

public final class HtmlButton implements Button {
    @Override
    public void render() {
        System.out.println("<button>Test Button</button>");
    }
}
