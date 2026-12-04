package com.jeferson.helloworld;

import android.util.JsonReader;
import android.util.JsonToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class PlaylistConfig {
    final boolean looping;
    final boolean ajustar;

    PlaylistConfig(boolean looping, boolean ajustar) {
        this.looping = looping;
        this.ajustar = ajustar;
    }

    static PlaylistConfig readConfig(InputStream input) throws IOException {
        boolean looping = true;
        boolean ajustar = false;
        Set<String> seen = new HashSet<>();
        try (JsonReader reader = reader(input)) {
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                if (!seen.add(name)) {
                    throw new IOException("Configuração repetida: " + name);
                }
                if (!name.equals("looping") && !name.equals("ajustar")) {
                    throw new IOException("Configuração desconhecida: " + name);
                }
                if (reader.peek() != JsonToken.BOOLEAN) {
                    throw new IOException(name + " deve ser true ou false.");
                }
                boolean value = reader.nextBoolean();
                if (name.equals("looping")) {
                    looping = value;
                } else {
                    ajustar = value;
                }
            }
            reader.endObject();
            requireEnd(reader);
            return new PlaylistConfig(looping, ajustar);
        } catch (IllegalStateException error) {
            throw new IOException("O conteúdo deve ser um objeto JSON válido.", error);
        }
    }

    static Map<String, Long> readOrder(InputStream input) throws IOException {
        Map<String, Long> order = new HashMap<>();
        try (JsonReader reader = reader(input)) {
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                if (name.isEmpty() || order.containsKey(name)) {
                    throw new IOException("Nome vazio ou repetido na ordem: " + name);
                }
                if (reader.peek() != JsonToken.NUMBER) {
                    throw new IOException("A ordem de " + name + " deve ser um número inteiro.");
                }
                try {
                    order.put(name, Long.parseLong(reader.nextString()));
                } catch (NumberFormatException error) {
                    throw new IOException("A ordem de " + name + " deve ser um número inteiro.", error);
                }
            }
            reader.endObject();
            requireEnd(reader);
            return order;
        } catch (IllegalStateException error) {
            throw new IOException("O conteúdo deve ser um objeto JSON válido.", error);
        }
    }

    static int compareNames(String left, String right, Map<String, Long> order) {
        Long leftOrder = order.get(left);
        Long rightOrder = order.get(right);
        if (leftOrder == null && rightOrder != null) {
            return 1;
        }
        if (leftOrder != null && rightOrder == null) {
            return -1;
        }
        if (leftOrder != null) {
            int position = Long.compare(leftOrder, rightOrder);
            if (position != 0) {
                return position;
            }
        }
        int nameOrder = String.CASE_INSENSITIVE_ORDER.compare(left, right);
        return nameOrder != 0 ? nameOrder : left.compareTo(right);
    }

    private static JsonReader reader(InputStream input) {
        return new JsonReader(new InputStreamReader(input, StandardCharsets.UTF_8));
    }

    private static void requireEnd(JsonReader reader) throws IOException {
        if (reader.peek() != JsonToken.END_DOCUMENT) {
            throw new IOException("Há conteúdo após o objeto JSON.");
        }
    }
}
