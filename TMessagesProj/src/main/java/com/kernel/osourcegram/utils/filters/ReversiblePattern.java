package com.kernel.osourcegram.utils.filters;

import java.util.Objects;
import java.util.regex.Pattern;

public record ReversiblePattern(Pattern pattern, boolean reversed) {}
