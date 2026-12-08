/*
 * This file is part of fabric-loom, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 FabricMC
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.fabricmc.loom.util.download;

import java.net.URI;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * A private read-through mirror that serves Mojang's download hosts at {@code <base>/maven/<host>/<path>}. Builds that
 * hold a token for it download Minecraft from it instead of from Mojang, whose servers sometimes time out.
 */
public record BuildCacheMirror(URI base, String token) {
	public static final String TOKEN_VARIABLE = "MINECRAFT_BUILD_CACHE_TOKEN";
	public static final String URL_VARIABLE = "MINECRAFT_BUILD_CACHE_URL";
	private static final String DEFAULT_URL = "https://minecraft-build-cache.iamkaf.workers.dev";
	private static final Set<String> MOJANG_HOSTS = Set.of(
			"piston-meta.mojang.com",
			"launchermeta.mojang.com",
			"piston-data.mojang.com",
			"libraries.minecraft.net",
			"resources.download.minecraft.net"
	);

	/** This run's mirror, or {@code null} when the environment holds no token. */
	public static final @Nullable BuildCacheMirror ENVIRONMENT = fromEnvironment();

	private static @Nullable BuildCacheMirror fromEnvironment() {
		String token = System.getenv(TOKEN_VARIABLE);

		if (token == null || token.isBlank()) {
			return null;
		}

		String url = System.getenv(URL_VARIABLE);
		return new BuildCacheMirror(URI.create(url == null || url.isBlank() ? DEFAULT_URL : url), token);
	}

	/**
	 * @return {@code url} on this mirror when it is on one of Mojang's download hosts, otherwise {@code null}
	 */
	public @Nullable URI mirror(URI url) {
		if (!"https".equals(url.getScheme()) || !MOJANG_HOSTS.contains(url.getHost())) {
			return null;
		}

		String base = this.base.toString();
		return URI.create((base.endsWith("/") ? base : base + "/") + "maven/" + url.getHost() + url.getRawPath());
	}
}
