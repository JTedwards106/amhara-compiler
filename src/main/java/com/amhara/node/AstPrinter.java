package com.amhara.node;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders any {@link Node} tree (ProgramNode, DeclarationNode, PlusNode,
 * etc.) as an indented, connector-style tree for display in the "AST" tab.
 *
 * Mostly generic via reflection, with two small, deliberate special cases
 * learned from the real node classes:
 * - StmtListNode is a transparent wrapper (it just carries one of
 * statements/params/args depending on where it's used), so it is never
 * shown as its own tree node - its contents are flattened directly into
 * whichever node holds it, matching the style of the sample trees in
 * the project report (Program's direct children are Declaration,
 * TryCatch, Display, etc., not a wrapper node).
 * - TryCatchNode's "tryBlock"/"catchBlock" fields are labelled explicitly
 * as "Try Block" / "Catch Block", again matching the report's style.
 *
 * Everything else is handled generically:
 * - Fields that are themselves a Node become child branches.
 * - Fields that are simple values (String, Integer, boolean, etc.) are
 * folded inline into the node's own label (e.g. "Number: 20").
 * - Anything else is ignored, so it never shows up or causes recursion
 * issues.
 */
public final class AstPrinter {

  private AstPrinter() {
  }

  public static String print(Object root) {
    StringBuilder sb = new StringBuilder();
    render(root, "", true, sb, true);
    return sb.toString();
  }

  private static void render(Object node, String prefix, boolean isLast, StringBuilder sb, boolean isRoot) {
    if (node == null) {
      return;
    }
    String connector = isRoot ? "" : (isLast ? "\u2514\u2500\u2500 " : "\u251c\u2500\u2500 ");
    sb.append(prefix).append(connector).append(labelFor(node)).append('\n');

    String childPrefix = isRoot ? "" : prefix + (isLast ? "    " : "\u2502   ");
    List<Object> children = childrenOf(node);
    for (int i = 0; i < children.size(); i++) {
      render(children.get(i), childPrefix, i == children.size() - 1, sb, false);
    }
  }

  /**
   * A synthetic tree label (e.g. "Try Block", "ParamList: a, b") with no
   * reflected fields of its own.
   */
  private static final class Leaf {
    final String text;
    final List<Object> children;

    Leaf(String text, List<Object> children) {
      this.text = text;
      this.children = children;
    }
  }

  private static String labelFor(Object node) {
    if (node instanceof Leaf leaf) {
      return leaf.text;
    }

    String className = node.getClass().getSimpleName();
    String simpleName = className.endsWith("Node") ? className.substring(0, className.length() - 4) : className;
    if (simpleName.isEmpty()) {
      simpleName = className;
    }

    List<String> attrs = new ArrayList<>();
    for (Field f : allFields(node.getClass())) {
      if (isTransparentWrapperField(f)) {
        continue; // handled separately by childrenOf()
      }
      Object value = readField(node, f);
      if (value == null) {
        continue;
      }
      if (isSimpleValue(value)) {
        attrs.add(value.toString());
      } else if (value instanceof List<?> list && !list.isEmpty() && isSimpleValue(list.get(0))) {
        List<String> parts = new ArrayList<>();
        for (Object item : list) {
          parts.add(String.valueOf(item));
        }
        attrs.add(String.join(", ", parts));
      }
    }

    if (attrs.isEmpty()) {
      return simpleName;
    }
    if (node instanceof StringNode && attrs.size() == 1) {
      return simpleName + ": \"" + attrs.get(0) + "\"";
    }
    return simpleName + ": " + String.join(", ", attrs);
  }

  private static List<Object> childrenOf(Object node) {
    if (node instanceof Leaf leaf) {
      return leaf.children;
    }

    List<Object> children = new ArrayList<>();
    for (Field f : allFields(node.getClass())) {
      Object value = readField(node, f);
      if (value == null) {
        continue;
      }

      if (value instanceof StmtListNode stmtList) {
        if (node instanceof TryCatchNode && "tryBlock".equals(f.getName())) {
          children.add(new Leaf("Try Block", flattenedStatements(stmtList)));
        } else if (node instanceof TryCatchNode && "catchBlock".equals(f.getName())) {
          children.add(new Leaf("Catch Block", flattenedStatements(stmtList)));
        } else {
          // Transparent wrapper: flatten its contents straight into this node's children.
          Leaf synthetic = stmtListAsLeafOrNull(stmtList);
          if (synthetic != null) {
            // ParamList-style: no real children to flatten, show as one informational leaf.
            children.add(synthetic);
          } else {
            children.addAll(flattenedStatements(stmtList));
          }
        }
        continue;
      }

      if (value instanceof Node) {
        children.add(value);
      } else if (value instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Node) {
        children.addAll(list);
      }
    }
    return children;
  }

  /**
   * The statements or args a StmtListNode is actually carrying (whichever list is
   * non-empty), as raw children.
   */
  private static List<Object> flattenedStatements(StmtListNode stmtList) {
    List<?> statements = reflectListField(stmtList, "statements");
    if (!statements.isEmpty()) {
      return new ArrayList<>(statements);
    }
    List<?> args = reflectListField(stmtList, "args");
    if (!args.isEmpty()) {
      return new ArrayList<>(args);
    }
    return List.of();
  }

  /**
   * If this StmtListNode is only carrying param names (a ParamList), represent it
   * as one informational leaf.
   */
  private static Leaf stmtListAsLeafOrNull(StmtListNode stmtList) {
    List<?> statements = reflectListField(stmtList, "statements");
    List<?> args = reflectListField(stmtList, "args");
    if (!statements.isEmpty() || !args.isEmpty()) {
      return null; // handled as flattened real children instead
    }
    List<?> params = reflectListField(stmtList, "params");
    if (params.isEmpty()) {
      return null; // genuinely empty (e.g. no-arg call/decl) - nothing to show
    }
    List<String> parts = new ArrayList<>();
    for (Object p : params) {
      parts.add(String.valueOf(p));
    }
    return new Leaf("ParamList: " + String.join(", ", parts), List.of());
  }

  private static List<?> reflectListField(Object obj, String fieldName) {
    for (Field f : allFields(obj.getClass())) {
      if (f.getName().equals(fieldName)) {
        Object v = readField(obj, f);
        if (v instanceof List<?> list) {
          return list;
        }
      }
    }
    return List.of();
  }

  /**
   * True for a StmtListNode-typed field that childrenOf() will fully expand into
   * real
   * child nodes (statements/args) - such fields should never also be echoed as
   * inline
   * text on the parent's own label.
   */
  private static boolean isTransparentWrapperField(Field f) {
    return StmtListNode.class.isAssignableFrom(f.getType());
  }

  private static Object readField(Object owner, Field f) {
    f.setAccessible(true);
    try {
      return f.get(owner);
    } catch (IllegalAccessException e) {
      return null;
    }
  }

  private static boolean isSimpleValue(Object value) {
    return value instanceof String
        || value instanceof Number
        || value instanceof Boolean
        || value instanceof Character;
  }

  /**
   * All declared fields from this class up through (but not including) Object,
   * skipping static fields.
   */
  private static List<Field> allFields(Class<?> type) {
    List<Field> fields = new ArrayList<>();
    for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
      for (Field f : c.getDeclaredFields()) {
        if (!Modifier.isStatic(f.getModifiers())) {
          fields.add(f);
        }
      }
    }
    return fields;
  }
}