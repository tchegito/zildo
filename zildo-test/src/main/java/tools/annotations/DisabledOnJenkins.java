package tools.annotations;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Retention(RUNTIME)
@Target({ TYPE })
public @interface DisabledOnJenkins {

	// If the runtime environment has the "IC" property declared, a class test annotated with that won't be executed
}
