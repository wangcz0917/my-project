package com.deskmedia.utils;

import com.aspose.words.Field;

public class FieldPair {
	private Field mStartField;
	private Field mEndField;

	public FieldPair(Field start, Field end) {
		mStartField = start;
		mEndField = end;
	}

	public Field StartField() {
		return mStartField;
	}

	public Field EndField() {
		return mEndField;
	}
	
	
	
}
