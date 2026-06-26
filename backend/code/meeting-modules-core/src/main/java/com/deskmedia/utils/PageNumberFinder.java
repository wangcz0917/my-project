package com.deskmedia.utils;

import com.aspose.words.*;

import java.util.*;
import java.util.List;

public class PageNumberFinder {
	/// <summary>
	/// 查找指定文档中节点的页码.
	/// </summary>
	public PageNumberFinder(Document doc) throws Exception {
		mDocument = doc;
		this.SplitNodesAcrossPages(true);
	}

	/// <summary>
	/// 检索节点开始的起始页。
	/// </summary>
	public int GetPage(Node node) throws NumberFormatException, Exception {
		CheckHasFoundPageNumbers();

		if (mNodeStartPageLookup.containsKey(node))
			return mNodeStartPageLookup.get(node);
		else
			return UnknownPageResult;
	}

	/// <summary>
	/// 返回指定节点跨越的页面数。如果节点包含在一个页面中，则返回“0”
	/// </summary>
	public int PageSpan(Node node) throws NumberFormatException, Exception {
		CheckHasFoundPageNumbers();
		return GetPageEnd(node) - GetPage(node);
	}

	/// <summary>
	/// 返回该节点结束的页码。
	/// </summary>
	public int GetPageEnd(Node node) throws NumberFormatException, Exception {
		CheckHasFoundPageNumbers();

		if (mNodeEndPageLookup.containsKey(node))
			return mNodeEndPageLookup.get(node);
		else
			return UnknownPageResult;
	}

	/// <summary>
	/// 返回包含在指定页面或直接属于文档主体的子页面上的所有节点的列表
	/// </summary>
	public ArrayList RetrieveAllNodesOnPages(int startPage, int endPage) throws NumberFormatException, Exception {
		ArrayList bodyPageNodes = new ArrayList();
		List<Node> allPageNodes = RetrieveAllNodesOnPages(startPage, endPage, NodeType.ANY);

		for (Node node : allPageNodes)
			if (node.getParentNode().getNodeType() == NodeType.BODY)
				bodyPageNodes.add(node);

		return bodyPageNodes;
	}

	/// <summary>
	/// 返回包含在指定页面或与指定节点类型匹配的页面中的任何位置的节点列表.
	/// </summary>
	public List<Node> RetrieveAllNodesOnPages(int startPage, int endPage, Integer nodeType) throws NumberFormatException, Exception {
		if (endPage < startPage) {
			try {
				throw new Exception("End page cannot be less than the start page.");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		CheckHasFoundPageNumbers();
		CheckPageListsPopulated();

		List<Node> pageNodes = new ArrayList<Node>();

		for (int page = startPage; page <= endPage; page++) {
			int pageKey = page + 1;
			if (mReversePageLookup.containsKey(pageKey)) {
				ArrayList<Node> arrayList = mReversePageLookup.get(pageKey);
				for (Node node : arrayList) {
					if (node.getParentNode() != null && (nodeType == NodeType.ANY || node.getNodeType() == nodeType) && !pageNodes.contains(node)) {
						pageNodes.add(node);
					}
				}
			}
		}
		return pageNodes;
	}

	/// <summary>
	/// 获取WORD全部页
	/// </summary>
	/// <param name="nodeType">元素类型</param>
	/// <returns>返回WORD页</returns>
	public List<WordPage> RetrieveAllPage(int nodeType) throws NumberFormatException, Exception {
		CheckHasFoundPageNumbers();
		CheckPageListsPopulated();

		List<WordPage> pages = new ArrayList<WordPage>();
		ArrayList<Node> arrayList = new ArrayList<Node>();
		for (int i = 0; i < mReversePageLookup.size(); i++) {
			ArrayList<Node> list = mReversePageLookup.get(i + 1);
			for (Node node : list) {
				if (node.getParentNode() != null && (nodeType == NodeType.ANY || node.getNodeType() == nodeType)) {
					arrayList.add(node);
				}
			}
			pages.add(new WordPage(arrayList, i + 1));
		}
		return pages;
	}

	/// <summary>
	/// 重新构建布局并重新计算页面编号。当文档的内容时使用此方法
	/// /已经修改，页码可能已经更改。
	/// </summary>
	public void RecalculatePageNumbers() throws NumberFormatException, Exception {
		System.out.println("重新构建布局");
		FindPageNumbersOfNodes();
	}

	/// <summary>
	/// 将出现在两个或多个页面上的节点分割为单独的节点，以便它们仍然以相同的方式出现
	/// 但不再出现在页面上。此重载不会分割区段。
	/// </summary>
	public void SplitNodesAcrossPages() throws Exception {
		SplitNodesAcrossPages(false);
	}

	/// <summary>
	/// 将出现在两个或多个页面上的节点分割为单独的节点，以便它们仍然以相同的方式出现
	/// 但不再出现在页面上。当splitSections为真时，跨页的部分也被分割。
	/// 这通常以每页一节结束，并使复制页连同页眉和页脚更容易
	/// </summary>
	public void SplitNodesAcrossPages(boolean splitSections) throws Exception {
		// 访问任何可能在页面上拆分的组合，并将它们拆分为独立的节点.
			mDocument.accept(new PageSplitter(mDocument, this, splitSections));
	}

	private void FindPageNumbersOfNodes() throws NumberFormatException, Exception {
		mNodeStartPageLookup = new HashMap<Node, Integer>();
		mNodeEndPageLookup = new HashMap<Node, Integer>();
		mReversePageLookup = null;

			// 首先插入字段的文档段落的结束。
			StoreSectionNumberFormatting();

			// 首先在段落的结尾插入字段文档。
			DocumentBuilder builder = new DocumentBuilder(mDocument);

			ArrayList nodesAcrossPages = InsertFieldsAtParagraphLevel(builder);

			// .如果任何段落跨度超过一页的页码子节点
			if (nodesAcrossPages.size() > 0)
				InsertFieldsAtInlineLevel(builder, nodesAcrossPages);

			// 添加任何无法处理的段落的最接近的页码
			FillInPageNumbersOfMissingNodes();

			// 在文档树中填充文档中所有其他节点的页码。
			PopulatePageNumbersToAllNodes();
			// 恢复段页码格式
			RestoreSectionNumberingSettings();
	}

	private void StoreSectionNumberFormatting() {
		sectionStartPageLookup = new HashMap<Section, Integer>();
		sectionNumberStyleLookup = new HashMap<Section, Integer>();

		SectionCollection sectionCollection = mDocument.getSections();
		
		for(int i = 0; i < sectionCollection.getCount() ; i++){
			Section section = sectionCollection.get(i);
			PageSetup ps = section.getPageSetup();

			if (ps.getRestartPageNumbering()) {
				sectionStartPageLookup.put(section, ps.getPageStartingNumber());
				ps.setRestartPageNumbering(false);
			}

			if (ps.getPageNumberStyle() != NumberStyle.ARABIC) {
				sectionNumberStyleLookup.put(section, ps.getPageNumberStyle());
				ps.setPageNumberStyle(NumberStyle.ARABIC);
			}
		}
	}

	private ArrayList InsertFieldsAtParagraphLevel(DocumentBuilder builder) throws Exception {
		System.out.println("isHidden ==  注销加载");
		ArrayList nodesAcrossPages = new ArrayList();
		Map<Node, FieldPair> fieldList = new HashMap<Node, FieldPair>();
			// 必须是快照才能避免新字段节点的存在包含
			NodeCollection<Paragraph> collection = mDocument.getChildNodes(NodeType.PARAGRAPH, true);

			for (Paragraph paragraph : collection) {
				if (!IsHeaderFooterType(paragraph) && !IsInlineStory(paragraph)) {
					boolean hasChildNodes = paragraph.hasChildNodes();

					// 移动到最近的有效节点。
					if (hasChildNodes)
						builder.moveTo(paragraph.getFirstChild());
					else
						builder.moveTo(paragraph);

					// 插入用于收集页面的临时页面字段 数字节点。 将字段设置为隐藏字段，因此字段不会影响文件的布局。
					builder.getFont().setHidden(true);
					Field fieldStart = builder.insertField("PAGE", "1");
					Field fieldEnd = fieldStart;
					builder.getFont().setHidden(false);

					// 当一些节点可以跨出时，对节点的末尾进行重复操作超过一页
					if (hasChildNodes) {
						builder.moveTo(paragraph);
						builder.getFont().setHidden(true);
						fieldEnd = builder.insertField("PAGE", "1");
						builder.getFont().setHidden(false);
					}
					// 将这些字段与节点一起存储在一对中代表.
					fieldList.put(paragraph, new FieldPair(fieldStart, fieldEnd));
				}
			}
			UpdateAndParsePageNumbers(fieldList, nodesAcrossPages);

			RemoveAllFields(fieldList);
		return nodesAcrossPages;
	}

	private void InsertFieldsAtInlineLevel(DocumentBuilder builder, ArrayList nodesAcrossPages) throws NumberFormatException, Exception {
		Map<Node, FieldPair> fieldList = new HashMap<Node, FieldPair>();
		ArrayList tempRuns = new ArrayList();
			for (Object obj : nodesAcrossPages) {
				CompositeNode composite = (CompositeNode) obj;
				Field previousField = null;

				ArrayList<Node> childNodes = new ArrayList();

				for (Node node : composite.getChildNodes(NodeType.ANY, true).toArray()) {
					childNodes.add(node);
				}
				for (Node node : childNodes) {
					if (!node.isComposite() || (node.getParentNode().getNodeType() == NodeType.PARAGRAPH)) {
						// 移动到最近的有效节点.

						builder.moveTo(node);

						builder.getFont().setHidden(true);

						Field fieldStart = previousField == null || previousField.getStart().getParentNode() != node.getParentNode() ? builder.insertField("PAGE", "1") : previousField;

						// 当一些节点可以跨出时，对节点的末尾进行重复操作超过一页。
						if (node.getNextSibling() != null) {
							builder.moveTo(node.getNextSibling());
						} else {
							node.getParentNode().appendChild(new Run(mDocument));
							builder.moveTo(node.getNextSibling());
							tempRuns.add(node.getParentNode().getLastChild());
						}

						builder.getFont().setHidden(true);
						Field fieldEnd = builder.insertField("PAGE", "1");
						previousField = fieldEnd;

						//将这些字段与节点一起存储在一对中 代表.
						fieldList.put(node, new FieldPair(fieldStart, fieldEnd));
					}
				}
			}
			for (Object run : tempRuns) {
				Run r = (Run) run;
				r.remove();
			}
		UpdateAndParsePageNumbers(fieldList, nodesAcrossPages);
		RemoveAllFields(fieldList);
	}

	private void PopulatePageNumbersToAllNodes() throws NumberFormatException, Exception {
		// 遍历文档中的每个节点，并从其中计算页码 组合的第一个和最后一个子节点或内联节点的父段。
		ArrayList<Node> reverseNodes = GetDocumentNodesInReverseOrder(mDocument);
		
		for (Node node : reverseNodes) {
			if (node.isComposite() && ((CompositeNode) node).hasChildNodes())
				AddNodePagesFromChildNodes(node);
			else
				AddPageNumbersForNode(node, GetPage(GetParentParagraph(node)), GetPageEnd(GetParentParagraph(node)));
		}
	}

	private void FillInPageNumbersOfMissingNodes() throws NumberFormatException, Exception {
		NodeCollection<Paragraph> childNodes = mDocument.getChildNodes(NodeType.PARAGRAPH, true);
		for (Paragraph paragraph : childNodes) {
			if (!IsHeaderFooterType(paragraph)) {
				if (HasUnknownPageNumber(paragraph)) {
					Node closestNode = FindClosestNeighbourNode(paragraph);
					AddPageNumbersForNode(paragraph, GetPage(closestNode), GetPageEnd(closestNode));
				}
			}
		}
	}

	private void RestoreSectionNumberingSettings() {
		SectionCollection sections = mDocument.getSections();
		for (Section section : sections) {
			PageSetup ps = section.getPageSetup();
			if (sectionStartPageLookup.containsKey(section)) {
				ps.setPageStartingNumber(sectionStartPageLookup.get(section));
				ps.setRestartPageNumbering(true);
			}

			if (sectionNumberStyleLookup.containsKey(section)){
				ps.setPageNumberStyle(sectionNumberStyleLookup.get(section));
			}
		}
	}

	private void UpdateAndParsePageNumbers(Map<Node, FieldPair> fieldList, ArrayList nodesAcrossPages)
			throws NumberFormatException, Exception {
			mDocument.updatePageLayout();
			try{
				mDocument.updateFields();
			}catch (Exception e){
			}

		for (Node node : fieldList.keySet()) {
			FieldPair nodeFields = fieldList.get(node);
			if (AddPageNumbersForNode(node, ParseFieldResult(nodeFields.StartField()), ParseFieldResult(nodeFields.EndField())))
				nodesAcrossPages.add(node);
		}
	}

	private void AddNodePagesFromChildNodes(Node node) throws NumberFormatException, Exception {
		CompositeNode composite = (CompositeNode) node;
		CompositeNode original = composite;

		if (composite.getFirstChild().getNodeType() == NodeType.CELL) {
			composite = FindRowPageNumbers(composite);
		} else if (composite.getNodeType() == NodeType.BODY) {
			Body body = ((Body) composite);
			for (HeaderFooter headerFooter : body.getParentSection().getHeadersFooters()) {
				AddPageNumbersForNode(headerFooter, GetPage(composite.getFirstChild()),
						GetPageEnd(composite.getFirstChild()));
			}
		}
		AddPageNumbersForNode(original, GetPage(composite.getFirstChild()), GetPageEnd(composite.getLastChild()));
	}

	private CompositeNode FindRowPageNumbers(CompositeNode composite) throws NumberFormatException, Exception {
		// 行大小是最长的子单元格.
		CompositeNode currentCell = (Cell) composite.getFirstChild();
		int maxSpan = PageSpan(currentCell);
		Iterator<CompositeNode> iterator = (Iterator<CompositeNode>)currentCell.iterator();
		
		while (iterator.hasNext()) {
			if(iterator.next() instanceof CompositeNode){
				try{
					CompositeNode node =  iterator.next();
					int cellSpan = PageSpan(node);
					if (cellSpan > maxSpan) {
						maxSpan = cellSpan;
						currentCell = node;
					}
				}catch(Exception e){
					
				}
			}
		}
		return currentCell;
	}

	private int ParseFieldResult(Field field) throws NumberFormatException, Exception {
		if (field != null && !"".equals(field.getResult().trim())) {
			int parseInt = Integer.parseInt(field.getResult());
			return parseInt;
		} else {
			return UnknownPageResult;
		}
	}

	public boolean AddPageNumbersForNode(Node node, int startPage, int endPage) {
		if (startPage != UnknownPageResult) {
			if (mNodeStartPageLookup.containsKey(node))
				mNodeStartPageLookup.remove(node);

			mNodeStartPageLookup.put(node, startPage);
		}

		if (endPage != UnknownPageResult) {
			if (mNodeEndPageLookup.containsKey(node))
				mNodeEndPageLookup.remove(node);

			mNodeEndPageLookup.put(node, endPage);
		}

		return startPage != endPage;
	}

	private Node FindClosestNeighbourNode(Node input) throws NumberFormatException, Exception {
		Node currentNodeForward = input;
		Node currentNodeBack = input;
		int forwardSteps = 0;
		int backwardSteps = 0;

		Node ancestor = input.getAncestor(InlineStory.class);
		if (ancestor != null)
			currentNodeForward = ancestor.getParentNode();

		while (currentNodeForward != null && (HasUnknownPageNumber(currentNodeForward))) {
			currentNodeForward = currentNodeForward.nextPreOrder(input.getDocument());
			forwardSteps++;
		}

		while (currentNodeBack != null && (HasUnknownPageNumber(currentNodeBack))) {
			currentNodeBack = currentNodeBack.previousPreOrder(input.getDocument());
			backwardSteps++;
		}

		if (currentNodeForward == null && currentNodeBack == null)
			return input;

		if (currentNodeForward == null)
			return currentNodeBack;
		else if (currentNodeBack == null)
			return currentNodeForward;

		return forwardSteps <= backwardSteps ? currentNodeForward : currentNodeBack;
	}

	private void CheckPageListsPopulated() throws NumberFormatException, Exception {
		if (mReversePageLookup == null) {
			mReversePageLookup = new HashMap<Integer, ArrayList>();
			// 将每个节点添加到表示在每个页面上找到的节点的列表中
			for (Node node : mDocument.getChildNodes(NodeType.ANY, true).toArray()) {
				if (!IsHeaderFooterType(node) && !HasUnknownPageNumber(node)) {

					int startPage = GetPage(node);
					int endPage = GetPageEnd(node);

					for (int page = startPage; page <= endPage; page++) {
						if (!mReversePageLookup.containsKey(page))
							mReversePageLookup.put(page, new ArrayList());

						mReversePageLookup.get(page).add(node);
					}
				}
			}
		}
	}

	private void RemoveAllFields(Map<Node, FieldPair> fieldList) throws Exception {

		Collection<FieldPair> values = fieldList.values();
			for (FieldPair field : values) {
				if (field.StartField().getStart().getParentNode() != null)
					field.StartField().remove();

				if (field.EndField().getStart().getParentNode() != null)
					field.StartField().remove();
			}
		fieldList.clear();
	}

	private ArrayList<Node> GetDocumentNodesInReverseOrder(Document doc) throws NumberFormatException, Exception {
		ArrayList<Node> nodes = new ArrayList<Node>();
		for (Node node : doc.getChildNodes(NodeType.ANY, true).toArray()) {
			if (!IsHeaderFooterType(node) && HasUnknownPageNumber(node))
				nodes.add(node);
		}
		Collections.reverse(nodes);
		nodes.add(doc);
		return nodes;
	}

	private boolean HasUnknownPageNumber(Node node) throws NumberFormatException, Exception {
		return GetPage(node) == UnknownPageResult || GetPageEnd(node) == UnknownPageResult;
	}

	private Paragraph GetParentParagraph(Node node) {
		return (Paragraph) node.getAncestor(NodeType.PARAGRAPH);
	}

	private boolean IsHeaderFooterType(Node node) {
		return node.getNodeType() == NodeType.HEADER_FOOTER || node.getAncestor(NodeType.HEADER_FOOTER) != null;
	}

	private boolean IsInlineStory(Node node) {
		return node.getAncestor(InlineStory.class) != null;
	}

	private void CheckHasFoundPageNumbers() throws NumberFormatException, Exception {
		if (mNodeStartPageLookup == null)
			FindPageNumbersOfNodes();
	}

	// 当前加载的文档
	private Document mDocument;
	// 缓存文档信息.
	private final int UnknownPageResult = 0;
	private Map<Node, Integer> mNodeStartPageLookup;
	private Map<Node, Integer> mNodeEndPageLookup;
	private Map<Integer, ArrayList> mReversePageLookup;
	private Map<Section, Integer> sectionStartPageLookup;
	private Map<Section, Integer> sectionNumberStyleLookup;
}
