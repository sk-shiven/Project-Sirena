package com.sirena.tokenizer;

import java.util.Locale;

/**
 * Pure Java implementation of the Porter Stemming Algorithm (Martin Porter, 1980).
 */
public final class PorterStemmer {

	private char[] b;
	private int k;
	private int j;

	public String stem(String word) {
		if (word == null || word.length() <= 2) {
			return word == null ? "" : word.toLowerCase(Locale.ROOT);
		}
		String lower = word.toLowerCase(Locale.ROOT);
		b = lower.toCharArray();
		k = b.length - 1;
		j = 0;

		if (k > 1) {
			step1();
			step2();
			step3();
			step4();
			step5();
			step6();
		}
		return new String(b, 0, k + 1);
	}

	private boolean cons(int i) {
		return switch (b[i]) {
			case 'a', 'e', 'i', 'o', 'u' -> false;
			case 'y' -> (i == 0) || !cons(i - 1);
			default -> true;
		};
	}

	private int m() {
		int n = 0;
		int i = 0;
		while (true) {
			if (i > j) {
				return n;
			}
			if (!cons(i)) {
				break;
			}
			i++;
		}
		i++;
		while (true) {
			while (true) {
				if (i > j) {
					return n;
				}
				if (cons(i)) {
					break;
				}
				i++;
			}
			i++;
			n++;
			while (true) {
				if (i > j) {
					return n;
				}
				if (!cons(i)) {
					break;
				}
				i++;
			}
			i++;
		}
	}

	private boolean vowelInStem() {
		for (int i = 0; i <= j; i++) {
			if (!cons(i)) {
				return true;
			}
		}
		return false;
	}

	private boolean doublec(int idx) {
		if (idx < 1) {
			return false;
		}
		return b[idx] == b[idx - 1] && cons(idx);
	}

	private boolean cvc(int i) {
		if (i < 2 || !cons(i) || cons(i - 1) || !cons(i - 2)) {
			return false;
		}
		char ch = b[i];
		return ch != 'w' && ch != 'x' && ch != 'y';
	}

	private boolean ends(String s) {
		int l = s.length();
		int o = k - l + 1;
		if (o < 0) {
			return false;
		}
		for (int i = 0; i < l; i++) {
			if (b[o + i] != s.charAt(i)) {
				return false;
			}
		}
		j = k - l;
		return true;
	}

	private void setTo(String s) {
		int l = s.length();
		int o = j + 1;
		char[] newBuf = new char[Math.max(b.length, o + l)];
		System.arraycopy(b, 0, newBuf, 0, o);
		b = newBuf;
		for (int i = 0; i < l; i++) {
			b[o + i] = s.charAt(i);
		}
		k = j + l;
	}

	private void r(String s) {
		if (m() > 0) {
			setTo(s);
		}
	}

	private void step1() {
		if (b[k] == 's') {
			if (ends("sses")) {
				k -= 2;
			} else if (ends("ies")) {
				setTo("i");
			} else if (b[k - 1] != 's') {
				k--;
			}
		}
		if (ends("eed")) {
			if (m() > 0) {
				k--;
			}
		} else if ((ends("ed") || ends("ing")) && vowelInStem()) {
			k = j;
			if (ends("at")) {
				setTo("ate");
			} else if (ends("bl")) {
				setTo("ble");
			} else if (ends("iz")) {
				setTo("ize");
			} else if (doublec(k)) {
				k--;
				char ch = b[k];
				if (ch == 'l' || ch == 's' || ch == 'z') {
					k++;
				}
			} else if (m() == 1 && cvc(k)) {
				setTo("e");
			}
		}
	}

	private void step2() {
		if (ends("y") && vowelInStem()) {
			b[k] = 'i';
		}
	}

	private void step3() {
		if (k == 0) {
			return;
		}
		switch (b[k - 1]) {
			case 'a':
				if (ends("ational")) {
					r("ate");
				} else if (ends("tional")) {
					r("tion");
				}
				break;
			case 'c':
				if (ends("enci")) {
					r("ence");
				} else if (ends("anci")) {
					r("ance");
				}
				break;
			case 'e':
				if (ends("izer")) {
					r("ize");
				}
				break;
			case 'l':
				if (ends("bli")) {
					r("ble");
				} else if (ends("alli")) {
					r("al");
				} else if (ends("entli")) {
					r("ent");
				} else if (ends("eli")) {
					r("e");
				} else if (ends("ousli")) {
					r("ous");
				}
				break;
			case 'o':
				if (ends("ization")) {
					r("ize");
				} else if (ends("ation")) {
					r("ate");
				} else if (ends("ator")) {
					r("ate");
				}
				break;
			case 's':
				if (ends("alism")) {
					r("al");
				} else if (ends("iveness")) {
					r("ive");
				} else if (ends("fulness")) {
					r("ful");
				} else if (ends("ousness")) {
					r("ous");
				}
				break;
			case 't':
				if (ends("aliti")) {
					r("al");
				} else if (ends("iviti")) {
					r("ive");
				} else if (ends("biliti")) {
					r("ble");
				}
				break;
			case 'g':
				if (ends("logi")) {
					r("log");
				}
				break;
			default:
				break;
		}
	}

	private void step4() {
		switch (b[k]) {
			case 'e':
				if (ends("icate")) {
					r("ic");
				} else if (ends("ative")) {
					r("");
				} else if (ends("alize")) {
					r("al");
				}
				break;
			case 'i':
				if (ends("iciti")) {
					r("ic");
				}
				break;
			case 'l':
				if (ends("ical")) {
					r("ic");
				} else if (ends("ful")) {
					r("");
				}
				break;
			case 's':
				if (ends("ness")) {
					r("");
				}
				break;
			default:
				break;
		}
	}

	private void step5() {
		if (k == 0) {
			return;
		}
		switch (b[k - 1]) {
			case 'a':
				if (!ends("al")) {
					return;
				}
				break;
			case 'c':
				if (!ends("ance") && !ends("ence")) {
					return;
				}
				break;
			case 'e':
				if (!ends("er")) {
					return;
				}
				break;
			case 'i':
				if (!ends("ic")) {
					return;
				}
				break;
			case 'l':
				if (!ends("able") && !ends("ible")) {
					return;
				}
				break;
			case 'n':
				if (!ends("ant") && !ends("ement") && !ends("ment") && !ends("ent")) {
					return;
				}
				break;
			case 'o':
				if ((!ends("ion") || j < 0 || (b[j] != 's' && b[j] != 't')) && !ends("ou")) {
					return;
				}
				break;
			case 's':
				if (!ends("ism")) {
					return;
				}
				break;
			case 't':
				if (!ends("ate") && !ends("iti")) {
					return;
				}
				break;
			case 'u':
				if (!ends("ous")) {
					return;
				}
				break;
			case 'v':
				if (!ends("ive")) {
					return;
				}
				break;
			case 'z':
				if (!ends("ize")) {
					return;
				}
				break;
			default:
				return;
		}
		if (m() > 1) {
			k = j;
		}
	}

	private void step6() {
		j = k;
		if (b[k] == 'e') {
			int a = m();
			if (a > 1 || (a == 1 && !cvc(k - 1))) {
				k--;
			}
		}
		if (b[k] == 'l' && doublec(k) && m() > 1) {
			k--;
		}
	}
}
