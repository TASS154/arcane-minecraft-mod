package com.arcane.entity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Leitura dos exports do Blockbench ({@code assets/arcane/geo} e {@code animations}) so por JSON, sem nenhuma classe do cliente:
 * serve ao servidor e aos testes (o modelo desenhavel e o de {@code client.model.BedrockGeo}).
 */
public final class GeoAssets {
  private GeoAssets() {}

  public static JsonObject json(String classpath) throws IOException {
    try (InputStream in = GeoAssets.class.getResourceAsStream(classpath)) {
      if (in == null) throw new IOException("recurso nao encontrado: " + classpath);
      return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
    }
  }

  public static boolean exists(String classpath) { return GeoAssets.class.getResource(classpath) != null; }

  /** Nomes das bones do modelo. */
  public static Set<String> bones(String model) throws IOException {
    Set<String> out = new LinkedHashSet<>();
    var geo = json("/assets/arcane/geo/" + model + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
    for (var b : geo.getAsJsonArray("bones")) out.add(b.getAsJsonObject().get("name").getAsString());
    return out;
  }

  /** Nomes curtos das animacoes do export (idle, attack...). */
  public static Set<String> clips(String model) throws IOException {
    Set<String> out = new LinkedHashSet<>();
    for (String k : json("/assets/arcane/animations/" + model + ".animation.json").getAsJsonObject("animations").keySet()) {
      out.add(k.substring(k.lastIndexOf('.') + 1));
    }
    return out;
  }
}
