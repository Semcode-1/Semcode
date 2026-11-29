package com.napier.sem;

import java.util.List;

public class ConsoleTablePrinter {

    public static void print(List<String> headers, List<List<String>> rows) {
        System.out.println(String.join(" | ", headers));
        System.out.println("----------------------------------------");

        for (List<String> row : rows) {
            System.out.println(String.join(" | ", row));
        }
    }
}
