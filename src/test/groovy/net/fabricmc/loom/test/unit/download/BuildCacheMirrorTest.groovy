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

package net.fabricmc.loom.test.unit.download

import net.fabricmc.loom.util.download.BuildCacheMirror
import net.fabricmc.loom.util.download.Download

class BuildCacheMirrorTest extends DownloadTest {
	def "Mojang downloads go through the mirror with the token"() {
		setup:
		def authorizations = []
		server.get("/maven/piston-meta.mojang.com/v1/packages/abc/26.1.json") {
			authorizations << it.header("Authorization")
			it.result("{}")
		}
		def mirror = new BuildCacheMirror(URI.create(PATH), "secret")

		when:
		def result = Download.create("https://piston-meta.mojang.com/v1/packages/abc/26.1.json")
				.buildCacheMirror(mirror)
				.downloadString()

		then:
		result == "{}"
		authorizations == ["Bearer secret"]
		mirror.mirror(URI.create("https://maven.fabricmc.net/x.jar")) == null
	}
}
