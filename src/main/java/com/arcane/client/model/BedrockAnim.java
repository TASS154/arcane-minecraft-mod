package com.arcane.client.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Animacoes do Blockbench ({@code assets/arcane/animations/<nome>.animation.json}) lidas em tempo de execucao: chaves de
 * rotacao, posicao e escala por bone, interpoladas de forma linear. Sao as animacoes PROPRIAS do mod (nenhuma do vanilla).
 */
public final class BedrockAnim {
  private BedrockAnim() {}

  /** Chaves de um canal: tempos crescentes (s) e um valor (3 numeros) por tempo. */
  public record Track(float[] times, float[][] values) {
    /** Valor no instante t (linear entre as chaves; antes da primeira e depois da ultima, o da ponta). */
    public void sample(float t, float[] out) {
      int n = times.length;
      if (n == 0) return;
      if (t <= times[0] || n == 1) { System.arraycopy(values[0], 0, out, 0, 3); return; }
      if (t >= times[n - 1]) { System.arraycopy(values[n - 1], 0, out, 0, 3); return; }
      int i = 1;
      while (times[i] < t) i++;
      float a = (t - times[i - 1]) / Math.max(1e-6f, times[i] - times[i - 1]);
      for (int k = 0; k < 3; k++) out[k] = values[i - 1][k] + (values[i][k] - values[i - 1][k]) * a;
    }
  }

  /** Canais de uma bone (qualquer um pode faltar). */
  public record BoneTracks(Track rot, Track pos, Track scale) {}

  /** Um clipe: duracao, se repete, se fica na ultima pose, e as bones que ele mexe. */
  public record Clip(String name, float length, boolean loop, boolean hold, Map<String, BoneTracks> bones) {
    /** Instante dentro do clipe para um tempo corrido (s): repete se loop, senao trava no fim. */
    public float local(float seconds) {
      if (length <= 0) return 0;
      return loop ? seconds % length : Math.max(0f, Math.min(length, seconds));
    }
  }

  private static final Map<String, Map<String, Clip>> CACHE = new HashMap<>();

  /** Clipes do modelo, pelo nome curto (idle, walk, attack...). */
  public static synchronized Map<String, Clip> clips(String model) {
    return CACHE.computeIfAbsent(model, m -> {
      try {
        return parse(BedrockGeo.readJson("/assets/arcane/animations/" + m + ".animation.json"));
      } catch (IOException e) {
        throw new IllegalStateException("animacoes de " + m + ": " + e.getMessage(), e);
      }
    });
  }

  static Map<String, Clip> parse(JsonObject doc) {
    Map<String, Clip> out = new HashMap<>();
    for (Map.Entry<String, JsonElement> e : doc.getAsJsonObject("animations").entrySet()) {
      String full = e.getKey();
      String shortName = full.substring(full.lastIndexOf('.') + 1);
      JsonObject a = e.getValue().getAsJsonObject();
      float length = a.has("animation_length") ? a.get("animation_length").getAsFloat() : 1f;
      boolean loop = false, hold = false;
      if (a.has("loop")) {
        var l = a.get("loop");
        if (l.getAsJsonPrimitive().isBoolean()) loop = l.getAsBoolean();
        else hold = "hold_on_last_frame".equals(l.getAsString());
      }
      Map<String, BoneTracks> bones = new HashMap<>();
      if (a.has("bones")) {
        for (Map.Entry<String, JsonElement> b : a.getAsJsonObject("bones").entrySet()) {
          JsonObject ch = b.getValue().getAsJsonObject();
          bones.put(b.getKey(), new BoneTracks(track(ch, "rotation"), track(ch, "position"), track(ch, "scale")));
        }
      }
      out.put(shortName, new Clip(shortName, length, loop, hold, bones));
    }
    return out;
  }

  private static Track track(JsonObject ch, String key) {
    if (!ch.has(key)) return null;
    JsonElement v = ch.get(key);
    List<float[]> frames = new ArrayList<>(); // {tempo, x, y, z}
    if (v.isJsonArray()) {
      var arr = v.getAsJsonArray();
      frames.add(new float[] {0, num(arr.get(0)), num(arr.get(1)), num(arr.get(2))});
    } else {
      for (Map.Entry<String, JsonElement> k : v.getAsJsonObject().entrySet()) {
        var arr = k.getValue().getAsJsonArray();
        frames.add(new float[] {Float.parseFloat(k.getKey()), num(arr.get(0)), num(arr.get(1)), num(arr.get(2))});
      }
    }
    frames.sort(Comparator.comparingDouble(f -> f[0]));
    float[] times = new float[frames.size()];
    float[][] vals = new float[frames.size()][3];
    for (int i = 0; i < frames.size(); i++) {
      times[i] = frames.get(i)[0];
      vals[i] = new float[] {frames.get(i)[1], frames.get(i)[2], frames.get(i)[3]};
    }
    return new Track(times, vals);
  }

  private static float num(JsonElement e) { return Float.parseFloat(e.getAsString()); }
}
