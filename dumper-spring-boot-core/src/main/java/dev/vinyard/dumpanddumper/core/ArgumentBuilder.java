package dev.vinyard.dumpanddumper.core;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A fluent builder for constructing command-line argument lists.
 *
 * <p>{@code ArgumentBuilder} provides a convenient, readable API to incrementally
 * build an ordered list of command-line arguments. It supports mandatory parameters,
 * optional parameters (silently skipped when no value is provided), boolean flags,
 * and conditional additions.</p>
 *
 * <h2>Usage example</h2>
 * <pre>{@code
 * String[] args = ArgumentBuilder.of()
 *         .addMandatory("--host", "localhost")
 *         .addMandatory("--port", "5432")
 *         .addOptional("--username", username)      // skipped if username is null/empty
 *         .addFlagIf(clean, "--clean")              // added only when clean == true
 *         .addFlag("--no-password")
 *         .addAll(extraArgs)                        // appends raw extra arguments
 *         .build();
 * }</pre>
 *
 * <p>All mutating methods return {@code this} so calls can be chained in a fluent style.</p>
 *
 * @author vinyard
 * @see dev.vinyard.dumpanddumper.core.CommandService
 */
public class ArgumentBuilder {

    private final List<String> arguments = new ArrayList<>();

    /**
     * Creates a new empty {@code ArgumentBuilder}.
     */
    public ArgumentBuilder() {
        // default constructor
    }

    /**
     * Static factory method that creates a new empty {@code ArgumentBuilder}.
     *
     * <p>Allows a more expressive entry point when using the fluent API:</p>
     * <pre>{@code
     * ArgumentBuilder.of().addFlag("--verbose").build();
     * }</pre>
     *
     * @return a new {@code ArgumentBuilder} instance
     */
    public static ArgumentBuilder of() {
        return new ArgumentBuilder();
    }

    /**
     * Adds a mandatory parameter followed by one or more values.
     *
     * <p>Both the parameter name and at least one value are required.
     * If the {@code values} array is {@code null} or empty, an
     * {@link IllegalArgumentException} is thrown.</p>
     *
     * @param param  the parameter name (e.g. {@code "--host"}), must not be blank
     * @param values one or more values associated with the parameter
     * @return this builder, for chaining
     * @throws IllegalArgumentException if {@code values} is {@code null} or empty,
     *                                  or if {@code param} is blank
     */
    public ArgumentBuilder addMandatory(String param, String... values) {
        if (ArrayUtils.isEmpty(values))
            throw new IllegalArgumentException("At least one value must be provided for parameter: " + param);

        return this.addOptional(param, values);
    }

    /**
     * Adds an optional parameter followed by its values.
     *
     * <p>If the {@code values} array is {@code null} or empty, the parameter
     * is silently skipped and the builder is returned unchanged. This is useful
     * for configuration properties that may or may not be set.</p>
     *
     * @param param  the parameter name (e.g. {@code "--username"}), must not be blank
     * @param values zero or more values; when empty the parameter is skipped entirely
     * @return this builder, for chaining
     * @throws IllegalArgumentException if {@code param} is blank
     */
    public ArgumentBuilder addOptional(String param, String... values) {
        if (ArrayUtils.isEmpty(values))
            return this;

        // Filter out null/blank values
        String[] filtered = Arrays.stream(values)
                .filter(StringUtils::isNotBlank)
                .toArray(String[]::new);

        if (filtered.length == 0)
            return this;

        add(param);
        Arrays.stream(filtered).forEach(this::add);

        return this;
    }

    /**
     * Adds a single raw argument (parameter name, value, or standalone flag).
     *
     * @param param the argument to add, must not be {@code null} or blank
     * @return this builder, for chaining
     * @throws IllegalArgumentException if {@code param} is {@code null} or blank
     */
    public ArgumentBuilder add(String param) {
        if (StringUtils.isBlank(param))
            throw new IllegalArgumentException("Parameter cannot be null or blank");

        arguments.add(param);

        return this;
    }

    /**
     * Adds a boolean flag (an argument with no associated value).
     *
     * <p>This is a semantic alias for {@link #add(String)} that makes the intent
     * clearer when adding flags like {@code --clean} or {@code --no-password}.</p>
     *
     * @param flag the flag to add (e.g. {@code "--verbose"}), must not be blank
     * @return this builder, for chaining
     * @throws IllegalArgumentException if {@code flag} is {@code null} or blank
     */
    public ArgumentBuilder addFlag(String flag) {
        return add(flag);
    }

    /**
     * Conditionally adds a boolean flag.
     *
     * <p>The flag is appended only when {@code condition} is {@code true};
     * otherwise the builder is returned unchanged.</p>
     *
     * <pre>{@code
     * builder.addFlagIf(properties.isClean(), "--clean");
     * }</pre>
     *
     * @param condition whether to add the flag
     * @param flag      the flag to add (e.g. {@code "--if-exists"}), must not be blank
     * @return this builder, for chaining
     * @throws IllegalArgumentException if the flag is added and is {@code null} or blank
     */
    public ArgumentBuilder addFlagIf(boolean condition, String flag) {
        if (condition)
            addFlag(flag);

        return this;
    }

    /**
     * Conditionally adds an optional parameter with its values.
     *
     * <p>Equivalent to calling {@link #addOptional(String, String...)} only
     * when {@code condition} is {@code true}.</p>
     *
     * @param condition whether to add the parameter
     * @param param     the parameter name
     * @param values    the values for the parameter
     * @return this builder, for chaining
     */
    public ArgumentBuilder addOptionalIf(boolean condition, String param, String... values) {
        if (condition)
            addOptional(param, values);

        return this;
    }

    /**
     * Appends multiple raw arguments at once.
     *
     * <p>{@code null} or blank entries are silently filtered out.
     * If the array itself is {@code null} or empty, the builder is returned unchanged.</p>
     *
     * @param params the arguments to add
     * @return this builder, for chaining
     */
    public ArgumentBuilder addAll(String... params) {
        if (ArrayUtils.isEmpty(params))
            return this;

        Arrays.stream(params)
                .filter(StringUtils::isNotBlank)
                .forEach(this::add);

        return this;
    }

    /**
     * Builds and returns the argument list as a {@code String} array.
     *
     * <p>The returned array is a snapshot — subsequent modifications to this
     * builder will not affect previously returned arrays.</p>
     *
     * @return a new {@code String[]} containing all accumulated arguments in order
     */
    public String[] build() {
        return arguments.toArray(String[]::new);
    }

    /**
     * Returns an unmodifiable view of the current argument list.
     *
     * @return an unmodifiable {@link List} of arguments in insertion order
     */
    public List<String> toList() {
        return Collections.unmodifiableList(arguments);
    }

    /**
     * Returns the number of arguments currently held by this builder.
     *
     * @return the argument count
     */
    public int size() {
        return arguments.size();
    }

    /**
     * Returns {@code true} if this builder contains no arguments.
     *
     * @return {@code true} when the argument list is empty
     */
    public boolean isEmpty() {
        return arguments.isEmpty();
    }

    /**
     * Returns a space-separated string representation of all arguments.
     *
     * <p>Useful for logging or debugging command lines.</p>
     *
     * @return all arguments joined by a single space
     */
    @Override
    public String toString() {
        return String.join(" ", arguments);
    }
}
