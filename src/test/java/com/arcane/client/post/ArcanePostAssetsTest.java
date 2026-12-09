package com.arcane.client.post;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Conferencia estatica do contorno do pulso (F6): os JSON existem, o post aponta para programas que existem, os uniforms do
 * programa batem com os do .fsh e com as constantes de {@link ArcanePost}. NAO compila o GLSL: isso so acontece no runClient.
 */
class ArcanePostAssetsTest {
  static final Path SHADERS = Path.of("src/main/resources/assets/arcane/shaders");
  static final Path POST = SHADERS.resolve("post/edge_pulse.json");
  static final Path PROGRAM_JSON = SHADERS.resolve("program/edge_pulse.json");
  static final Path VSH = SHADERS.resolve("program/edge_pulse.vsh");
  static final Path FSH = SHADERS.resolve("program/edge_pulse.fsh");
  /** Uniforms que o jogo preenche sozinho em todo passe (nao sao escalares do mod). */
  static final Set<String> VANILLA_UNIFORMS = Set.of("ProjMat", "OutSize");

  static JsonObject json(Path path) throws IOException {
    return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
  }

  static String text(Path path) throws IOException {
    return Files.readString(path, StandardCharsets.UTF_8);
  }

  @Test
  void allFourFilesExist() {
    for (Path p : new Path[] {POST, PROGRAM_JSON, VSH, FSH}) assertTrue(Files.isRegularFile(p), "falta " + p);
  }

  @Test
  void theArcanePostConstantsPointAtThoseFiles() {
    assertEquals("shaders/post/edge_pulse.json", ArcanePost.EDGE_PULSE_POST);
    assertTrue(POST.toString().replace('\\', '/').endsWith(ArcanePost.EDGE_PULSE_POST), "a constante e o arquivo do post");
    assertEquals("edge_pulse", ArcanePost.EDGE_PULSE_PROGRAM);
    assertEquals(ArcanePost.EDGE_PULSE_PROGRAM, POST.getFileName().toString().replace(".json", ""));
  }

  @Test
  void postPointsAtEdgePulseAndReadsMainDepth() throws IOException {
    JsonObject post = json(POST);
    JsonArray passes = post.getAsJsonArray("passes");
    JsonObject edge = null;
    for (JsonElement e : passes) {
      JsonObject pass = e.getAsJsonObject();
      if (("arcane:" + ArcanePost.EDGE_PULSE_PROGRAM).equals(pass.get("name").getAsString())) edge = pass;
    }
    assertNotNull(edge, "o post tem um passe do programa arcane:edge_pulse");
    assertEquals("minecraft:main", edge.get("intarget").getAsString(), "le a cena pronta");
    JsonArray aux = edge.getAsJsonArray("auxtargets");
    assertNotNull(aux, "o passe le a profundidade como auxtarget");
    boolean depth = false;
    for (JsonElement e : aux) {
      JsonObject a = e.getAsJsonObject();
      if ("minecraft:main:depth".equals(a.get("id").getAsString()) && ArcanePost.DEPTH_SAMPLER.equals(a.get("name").getAsString())) depth = true;
    }
    assertTrue(depth, "auxtarget DepthSampler = minecraft:main:depth");
    // a cena volta para o alvo principal (passe blit do jogo base), sem usar o slot unico do GameRenderer
    JsonObject last = passes.get(passes.size() - 1).getAsJsonObject();
    assertEquals("minecraft:main", last.get("outtarget").getAsString(), "o resultado volta ao alvo principal");
  }

  @Test
  void everyArcanePassReferencesExistingProgramFiles() throws IOException {
    JsonObject post = json(POST);
    Set<String> targets = new LinkedHashSet<>();
    post.getAsJsonArray("targets").forEach(t -> targets.add(t.getAsString()));
    for (JsonElement e : post.getAsJsonArray("passes")) {
      JsonObject pass = e.getAsJsonObject();
      String name = pass.get("name").getAsString();
      for (String key : new String[] {"intarget", "outtarget"}) {
        String t = pass.get(key).getAsString();
        assertTrue(t.equals("minecraft:main") || targets.contains(t), "alvo desconhecido no passe " + name + ": " + t);
      }
      if (!name.startsWith("arcane:")) continue; // "blit" e do jogo base
      Path program = SHADERS.resolve("program/" + name.substring("arcane:".length()) + ".json");
      assertTrue(Files.isRegularFile(program), "passe " + name + " sem programa: " + program);
      JsonObject prog = json(program);
      for (String stage : new String[] {"vertex", "fragment"}) {
        String ref = prog.get(stage).getAsString();
        assertTrue(ref.startsWith("arcane:"), stage + " do programa deve ser do mod: " + ref);
        String ext = stage.equals("vertex") ? ".vsh" : ".fsh";
        Path file = SHADERS.resolve("program/" + ref.substring("arcane:".length()) + ext);
        assertTrue(Files.isRegularFile(file), "programa " + name + " sem " + stage + ": " + file);
      }
    }
  }

  @Test
  void programJsonSamplersAndUniformsMatchTheFragmentShaderAndArcanePost() throws IOException {
    JsonObject prog = json(PROGRAM_JSON);
    String fsh = text(FSH), vsh = text(VSH);

    Set<String> samplers = new LinkedHashSet<>();
    prog.getAsJsonArray("samplers").forEach(s -> samplers.add(s.getAsJsonObject().get("name").getAsString()));
    assertEquals(Set.of(ArcanePost.DIFFUSE_SAMPLER, ArcanePost.DEPTH_SAMPLER), samplers);
    Matcher sm = Pattern.compile("uniform\\s+sampler2D\\s+(\\w+)\\s*;").matcher(fsh);
    Set<String> fshSamplers = new LinkedHashSet<>();
    while (sm.find()) fshSamplers.add(sm.group(1));
    assertEquals(samplers, fshSamplers, "samplers do .json x .fsh");

    Map<String, JsonObject> declared = new HashMap<>();
    prog.getAsJsonArray("uniforms").forEach(u -> declared.put(u.getAsJsonObject().get("name").getAsString(), u.getAsJsonObject()));
    Set<String> scalars = new LinkedHashSet<>(declared.keySet());
    scalars.removeAll(VANILLA_UNIFORMS);
    assertEquals(new LinkedHashSet<>(ArcanePost.UNIFORMS), scalars, "uniforms escalares do .json x constantes de ArcanePost");
    assertEquals(VANILLA_UNIFORMS, Set.of("ProjMat", "OutSize"));
    assertTrue(declared.keySet().containsAll(VANILLA_UNIFORMS), "ProjMat e OutSize declarados");
    for (String name : ArcanePost.UNIFORMS) {
      JsonObject u = declared.get(name);
      assertEquals("float", u.get("type").getAsString(), name + " e escalar");
      assertEquals(1, u.get("count").getAsInt(), name + " e escalar");
      assertEquals(1, u.getAsJsonArray("values").size(), name + " tem um valor padrao");
    }

    Matcher fm = Pattern.compile("uniform\\s+float\\s+(\\w+)\\s*;").matcher(fsh);
    Set<String> fshScalars = new LinkedHashSet<>();
    while (fm.find()) fshScalars.add(fm.group(1));
    assertEquals(new LinkedHashSet<>(ArcanePost.UNIFORMS), fshScalars, "uniforms float do .fsh x constantes de ArcanePost");
    assertTrue(fsh.contains("uniform vec2 OutSize;"), ".fsh usa OutSize para o tamanho do texel");
    assertTrue(vsh.contains("uniform mat4 ProjMat;") && vsh.contains("uniform vec2 OutSize;"), ".vsh declara ProjMat e OutSize");
    assertEquals(ArcanePost.UNIFORMS.size(), new LinkedHashSet<>(ArcanePost.UNIFORMS).size(), "sem nome repetido");
    for (String name : ArcanePost.UNIFORMS) {
      // declarado e USADO (um uniform nao usado some do programa e o jogo avisa "could not find uniform")
      Matcher use = Pattern.compile("\\b" + name + "\\b").matcher(fsh);
      int n = 0;
      while (use.find()) n++;
      assertTrue(n >= 2, "uniform declarado mas nao usado no .fsh: " + name);
    }
  }

  @Test
  void shaderStagesAgreeOnVersionAndVarying() throws IOException {
    String fsh = text(FSH), vsh = text(VSH);
    assertTrue(fsh.startsWith("#version 150") && vsh.startsWith("#version 150"));
    assertTrue(vsh.contains("out vec2 texCoord;") && fsh.contains("in vec2 texCoord;"), "texCoord sai do .vsh e entra no .fsh");
    assertTrue(vsh.contains("in vec4 Position;"));
    assertTrue(json(PROGRAM_JSON).getAsJsonArray("attributes").toString().contains("Position"));
    assertTrue(fsh.contains("out vec4 fragColor;"));
    for (String src : new String[] {fsh, vsh}) {
      assertEquals(count(src, '{'), count(src, '}'), "chaves balanceadas");
      assertEquals(count(src, '('), count(src, ')'), "parenteses balanceados");
      assertFalse(src.contains("#include"), "sem #include (nao existe no GLSL dos efeitos)");
    }
    assertTrue(fsh.contains("void main()") && vsh.contains("void main()"));
  }

  @Test
  void glslConstantsMatchArcanePostAndPulseMath() throws IOException {
    String fsh = text(FSH);
    Map<String, Float> found = new HashMap<>();
    Matcher m = Pattern.compile("const\\s+float\\s+(\\w+)\\s*=\\s*([0-9.]+)\\s*;").matcher(fsh);
    while (m.find()) found.put(m.group(1), Float.parseFloat(m.group(2)));
    assertEquals(ArcanePost.GLSL_CONSTANTS.keySet(), found.keySet(), "as constantes do .fsh sao as de ArcanePost");
    for (var e : ArcanePost.GLSL_CONSTANTS.entrySet()) {
      assertEquals(e.getValue(), found.get(e.getKey()), 1e-6f, "constante " + e.getKey() + " diferente entre o .fsh e ArcanePost");
    }
    // faixa e rastro: o post usa os mesmos pesos do disco da geometria
    assertEquals(com.arcane.client.render.PulseMath.TRAIL_WEIGHT, found.get("TRAIL_WEIGHT"), 1e-6f);
    assertEquals(com.arcane.client.render.PulseMath.BAND_WEIGHT, found.get("BAND_WEIGHT"), 1e-6f);
  }

  private static int count(String s, char c) {
    int n = 0;
    for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
    return n;
  }
}
