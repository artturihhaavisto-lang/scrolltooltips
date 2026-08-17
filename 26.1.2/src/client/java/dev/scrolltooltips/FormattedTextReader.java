package dev.scrolltooltips;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

final class FormattedTextReader {
	private FormattedTextReader() {
	}

	static String read(FormattedCharSequence text) {
		StringBuilder out = new StringBuilder();
		text.accept(new FormattedCharSink() {
			private int lastIndex = -1;

			@Override
			public boolean accept(int index, Style style, int codePoint) {
				if (index <= lastIndex) {
					return false;
				}
				lastIndex = index;
				out.appendCodePoint(codePoint);
				return true;
			}
		});
		return out.toString();
	}
}
