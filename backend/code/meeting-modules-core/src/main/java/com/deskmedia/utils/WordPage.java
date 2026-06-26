package com.deskmedia.utils;

import com.aspose.words.Node;

import java.util.ArrayList;
import java.util.List;

public class WordPage {
	private List<Node> pageNodes = new ArrayList<Node>();
	private int pageNum = 0;

	public WordPage(List<Node> pageNodes, int pageNum) {
		this.pageNodes = pageNodes;
		this.pageNum = pageNum;
	}

	public List<Node> getPageNodes() {
		return pageNodes;
	}

	public void setPageNodes(List<Node> pageNodes) {
		this.pageNodes = pageNodes;
	}

	public int getPageNum() {
		return pageNum;
	}

	public void setPageNum(int pageNum) {
		this.pageNum = pageNum;
	}

}
