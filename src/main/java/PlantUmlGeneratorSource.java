import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.utils.SourceRoot;

public class PlantUmlGeneratorSource {

	private final String srcDir;
	private final String basePackage;

	public PlantUmlGeneratorSource(String srcDir, String basePackage) {
		this.srcDir = srcDir;
		this.basePackage = basePackage;
	}

	public String generate() throws Exception {
		SourceRoot root = new SourceRoot(Paths.get(srcDir));
		List<ParseResult<CompilationUnit>> units = root.tryToParse();
		Map<String, TypeDeclaration<?>> types = new LinkedHashMap<>();

		for (ParseResult<CompilationUnit> cu : units) {
			if (!cu.getResult().isPresent())
				continue;
			cu.getResult().get().getTypes().forEach(t -> {
				String fq = getQualifiedName(cu, t);
				types.put(fq, t);
			});
		}

		StringBuilder sb = new StringBuilder();
		sb.append("@startuml\n");
		sb.append("skinparam classAttributeIconSize 0\n\n");

		// declarations
		for (Map.Entry<String, TypeDeclaration<?>> e : types.entrySet()) {
			TypeDeclaration<?> t = e.getValue();
			String name = t.getNameAsString();
			if (t.isClassOrInterfaceDeclaration()) {
				ClassOrInterfaceDeclaration ci = (ClassOrInterfaceDeclaration) t;
				if (ci.isInterface())
					sb.append("interface ").append(name).append(" {\n");
				else if (ci.isAbstract())
					sb.append("abstract class ").append(name).append(" {\n");
				else
					sb.append("class ").append(name).append(" {\n");

				// fields
				for (FieldDeclaration fd : ci.getFields()) {
					for (VariableDeclarator v : fd.getVariables()) {
						String vis = fd.isPublic() ? "+" : fd.isProtected() ? "#" : fd.isPrivate() ? "-" : "~";
						sb.append("  ").append(vis).append(" ").append(v.getNameAsString()).append(" : ")
								.append(v.getType().asString()).append("\n");
					}
				}
				// methods
				for (MethodDeclaration md : ci.getMethods()) {
					String vis = md.isPublic() ? "+" : md.isProtected() ? "#" : md.isPrivate() ? "-" : "~";
					String params = md.getParameters().stream()
							.map(p -> p.getType().asString() + " " + p.getNameAsString())
							.collect(Collectors.joining(", "));
					sb.append("  ").append(vis).append(" ").append(md.getNameAsString()).append("(").append(params)
							.append(") : ").append(md.getType().asString()).append("\n");
				}
				sb.append("}\n\n");
			}
		}

		// relationships
		for (TypeDeclaration<?> t : types.values()) {
			if (!(t instanceof ClassOrInterfaceDeclaration))
				continue;
			ClassOrInterfaceDeclaration ci = (ClassOrInterfaceDeclaration) t;
			String name = ci.getNameAsString();
			// extends / implements
			for (ClassOrInterfaceType ext : ci.getExtendedTypes()) {
				sb.append(ext.getNameAsString()).append(" <|-- ").append(name).append("\n");
			}
			for (ClassOrInterfaceType impl : ci.getImplementedTypes()) {
				sb.append(impl.getNameAsString()).append(" <|.. ").append(name).append("\n");
			}
			// associations: fields referencing other types we parsed
			for (FieldDeclaration fd : ci.getFields()) {
				fd.getVariables().forEach(v -> {
					String tname = v.getType().asString();
					// simple heuristic: if we have a type with that simple name, connect
					types.keySet().stream().filter(k -> k.endsWith("." + tname) || k.endsWith("$" + tname)).findFirst()
							.ifPresent(found -> {
								String targetSimple = tname;
								sb.append(name).append(" --> ").append(targetSimple).append(" : ")
										.append(v.getNameAsString()).append("\n");
							});
				});
			}
		}

		sb.append("\n@enduml\n");
		return sb.toString();
	}

	private String getQualifiedName(ParseResult<CompilationUnit> cu, TypeDeclaration<?> t) {
		String pkg = cu.getResult().get().getPackageDeclaration().map(pd -> pd.getNameAsString()).orElse("");
		return t.getNameAsString();
	}

	public static void main(String[] args) throws Exception {
		if (args.length != 2) {
			System.err.println("Usage: java PlantUmlGeneratorSource <src-root> <base.package>");
			System.exit(2);
		}
		PlantUmlGeneratorSource g = new PlantUmlGeneratorSource(args[0], args[1]);
		System.out.println(g.generate());
	}
}
