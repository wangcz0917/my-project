package com.deskmedia.utils;

import com.aspose.words.*;

import java.util.ArrayList;
import java.util.Collections;

public class PageSplitter extends DocumentVisitor {
	
	public PageSplitter(Document doc, PageNumberFinder finder, boolean splitSections) throws Exception {
		mFinder = finder;
		mIsSplitSections = splitSections;

		// 找到开始和结束不同页面的运行，并将它们分割.
		int runsSplit = SplitRunsAcrossPages(doc);

		// 如果出现了分裂，页码必须重新计算。.
		if (runsSplit > 0)
			finder.RecalculatePageNumbers();

		// 将链接的页眉页脚复制到每个部分，这样它们就不会出现在提取的文档中如果前一节没有.
		CopyLinkedHeaderFooters(doc);
	}
	@Override
	public int visitSectionStart(Section section) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(section);
	}
	@Override
	public int visitParagraphStart(Paragraph paragraph) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(paragraph);
	}

	public int visitTableStart(Table table) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(table);
	}
	@Override
	public int visitRowStart(Row row) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(row);
	}
	@Override
	public int visitCellStart(Cell cell) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(cell);
	}

	@Override
	public int visitStructuredDocumentTagStart(StructuredDocumentTag sdt) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(sdt);
	}
	@Override
	public int visitSmartTagStart(SmartTag smartTag) throws NumberFormatException, Exception {
		return ContinueIfCompositeAcrossPageElseSkip(smartTag);
	}
	@Override
	public int visitSmartTagEnd(SmartTag smartTag) throws Exception {
		SplitComposite(smartTag);
		return VisitorAction.CONTINUE;
	}

	@Override
	public int visitStructuredDocumentTagEnd(StructuredDocumentTag sdt) throws Exception {
		SplitComposite(sdt);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitCellEnd(Cell cell) throws Exception {
		SplitComposite(cell);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitRowEnd(Row row) throws Exception {
		SplitComposite(row);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitTableEnd(Table table) throws Exception {
		SplitComposite(table);
		return VisitorAction.CONTINUE;
	}
	
	
	@Override
	public int visitDocumentStart(Document doc) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(doc);
	}
	@Override
	public int visitDocumentEnd(Document doc) throws Exception {
		// TODO Auto-generated method stub
		return super.visitDocumentEnd(doc);
	}
	@Override
	public int visitBodyStart(Body body) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(body);
	}
	@Override
	public int visitBodyEnd(Body body) throws Exception {
		return super.visitBodyEnd(body);
	}
	@Override
	public int visitHeaderFooterStart(HeaderFooter headerFooter) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(headerFooter);
	}
	@Override
	public int visitHeaderFooterEnd(HeaderFooter headerFooter) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(headerFooter);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitRun(Run run) throws Exception {
		// TODO Auto-generated method stub
		return super.visitRun(run);
	}
	@Override
	public int visitFieldStart(FieldStart fieldStart) throws Exception {
		// TODO Auto-generated method stub
		return super.visitFieldStart(fieldStart);
	}
	@Override
	public int visitFieldSeparator(FieldSeparator fieldSeparator) throws Exception {
		// TODO Auto-generated method stub
		return super.visitFieldSeparator(fieldSeparator);
	}
	@Override
	public int visitFieldEnd(FieldEnd fieldEnd) throws Exception {
		// TODO Auto-generated method stub
		
		return super.visitFieldEnd(fieldEnd);
	}
	@Override
	public int visitFormField(FormField formField) throws Exception {
		// TODO Auto-generated method stub
		return super.visitFormField(formField);
	}
	@Override
	public int visitBookmarkStart(BookmarkStart bookmarkStart) throws Exception {
		// TODO Auto-generated method stub
		return super.visitBookmarkStart(bookmarkStart);
	}
	@Override
	public int visitBookmarkEnd(BookmarkEnd bookmarkEnd) throws Exception {
		// TODO Auto-generated method stub
		return super.visitBookmarkEnd(bookmarkEnd);
	}
	@Override
	public int visitFootnoteStart(Footnote footnote) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(footnote);
	}
	@Override
	public int visitFootnoteEnd(Footnote footnote) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(footnote);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitCommentStart(Comment comment) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(comment);
	}
	@Override
	public int visitCommentEnd(Comment comment) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(comment);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitEditableRangeStart(EditableRangeStart editableRangeStart) throws Exception {
		// TODO Auto-generated method stub
		return super.visitEditableRangeStart(editableRangeStart);
	}
	@Override
	public int visitEditableRangeEnd(EditableRangeEnd editableRangeEnd) throws Exception {
		// TODO Auto-generated method stub
		return super.visitEditableRangeEnd(editableRangeEnd);
	}
	@Override
	public int visitShapeStart(Shape shape) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(shape);
	}
	@Override
	public int visitShapeEnd(Shape shape) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(shape);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitGroupShapeStart(GroupShape groupShape) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(groupShape);
	}
	@Override
	public int visitGroupShapeEnd(GroupShape groupShape) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(groupShape);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitOfficeMathStart(OfficeMath officeMath) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(officeMath);
	}
	@Override
	public int visitOfficeMathEnd(OfficeMath officeMath) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(officeMath);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitSpecialChar(SpecialChar specialChar) throws Exception {
		// TODO Auto-generated method stub
		return super.visitSpecialChar(specialChar);
	}
	@Override
	public int visitAbsolutePositionTab(AbsolutePositionTab tab) throws Exception {
		// TODO Auto-generated method stub
		return super.visitAbsolutePositionTab(tab);
	}
	@Override
	public int visitGlossaryDocumentStart(GlossaryDocument glossary) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(glossary);
	}
	@Override
	public int visitGlossaryDocumentEnd(GlossaryDocument glossary) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(glossary);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitBuildingBlockStart(BuildingBlock block) throws Exception {
		// TODO Auto-generated method stub
		return ContinueIfCompositeAcrossPageElseSkip(block);
	}
	@Override
	public int visitBuildingBlockEnd(BuildingBlock block) throws Exception {
		// TODO Auto-generated method stub
		SplitComposite(block);
		return VisitorAction.CONTINUE;
	}
	@Override
	public int visitCommentRangeEnd(CommentRangeEnd commentRangeEnd) throws Exception {
		// TODO Auto-generated method stub
		return super.visitCommentRangeEnd(commentRangeEnd);
	}
	@Override
	public int visitSubDocument(SubDocument subDocument) throws Exception {
		// TODO Auto-generated method stub
		return super.visitSubDocument(subDocument);
	}
	@Override
    public int visitParagraphEnd(Paragraph paragraph) throws Exception
    {
    	ArrayList<Paragraph> splitComposite = SplitComposite(paragraph);
        for(Paragraph clonePara : splitComposite)
        {
            // 从克隆的段落中删除列表，但是保持缩进编号不变 因为这段话应该是前面那项的一部分.
            if (paragraph.isListItem())
            {
                double textPosition = clonePara.getListFormat().getListLevel().getTextPosition();
                clonePara.getListFormat().removeNumbers();
                clonePara.getParagraphFormat().setLeftIndent(textPosition);
            }

            // 重新设置表中分割段落的间距，因为额外的间距可能会使它们看起来不同.
            if (paragraph.isInCell())
            {
                clonePara.getParagraphFormat().setSpaceBefore(0);
                paragraph.getParagraphFormat().setSpaceAfter(0);
            }
        }

        return VisitorAction.CONTINUE;
    }
    @Override
	public int visitSectionEnd(Section section) throws Exception {
		if (mIsSplitSections) {
			ArrayList<Section> splitComposite = SplitComposite(section);
			for (Section cloneSection : splitComposite) {
				cloneSection.getPageSetup().setSectionStart(SectionStart.CONTINUOUS);
				cloneSection.getPageSetup().setPageStartingNumber(section.getPageSetup().getPageStartingNumber()
						+ (section.getDocument().indexOf(cloneSection) - section.getDocument().indexOf(section)));
				cloneSection.getPageSetup().setDifferentFirstPageHeaderFooter(false);
			}

			// 为该部分的主体添加新的页面编号
			mFinder.AddPageNumbersForNode(section.getBody(), mFinder.GetPage(section), mFinder.GetPageEnd(section));
		}
		return VisitorAction.CONTINUE;
	}
	private int ContinueIfCompositeAcrossPageElseSkip(CompositeNode composite) throws NumberFormatException, Exception {
		return (mFinder.PageSpan(composite) > 0) ? VisitorAction.SKIP_THIS_NODE : VisitorAction.CONTINUE;

	}

	private ArrayList SplitComposite(CompositeNode composite) throws Exception {
		ArrayList<Node> splitNodes = new ArrayList();
		ArrayList<Node> findChildSplitPositions = FindChildSplitPositions(composite);
		for (Node splitNode : findChildSplitPositions) {
			splitNodes.add(SplitCompositeAtNode(composite, splitNode));
		}

		return splitNodes;
	}

	private void CopyLinkedHeaderFooters(Document doc) throws Exception {
		for (Section section : doc.getSections().toArray()) {
			if (section != doc.getFirstSection()) {

				Section previousSection = (Section) section.getPreviousSibling();
				
				HeaderFooterCollection previousHeaderFooters = previousSection.getHeadersFooters();
				for (HeaderFooter headerFooter : section.getHeadersFooters()) {
					System.out.println(headerFooter);
				}
				if (!section.getPageSetup().getRestartPageNumbering()) {
					section.getPageSetup().setRestartPageNumbering(true);
					section.getPageSetup().setPageStartingNumber(previousSection.getPageSetup().getPageStartingNumber() + mFinder.PageSpan(previousSection) + 1);
				}
				for (HeaderFooter headerFooter : previousHeaderFooters) {
					if (section.getHeadersFooters().getByHeaderFooterType(headerFooter.getHeaderFooterType()) == null) {
						HeaderFooter newHeaderFooter = (HeaderFooter)previousHeaderFooters.getByHeaderFooterType(headerFooter.getHeaderFooterType()).deepClone(true);
						
						section.getHeadersFooters().add(newHeaderFooter);
						newHeaderFooter.getRange().updateFields();
//
//						HeaderFooter newHeaderFooter  =  node;
//						newHeaderFooter.getRange().updateFields();
					}
				}
			}
		}
	}
	
	/*private void CopyLinkedHeaderFooters(Document doc)
    {
        foreach (Section section in doc.Sections)
        {
            if (section != doc.FirstSection)
            
            
            
            {
                Section previousSection = (Section)section.PreviousSibling;
                HeaderFooterCollection previousHeaderFooters = previousSection.HeadersFooters;

                if (!section.PageSetup.RestartPageNumbering)
                {
                    section.PageSetup.RestartPageNumbering = true;
                    section.PageSetup.PageStartingNumber = previousSection.PageSetup.PageStartingNumber + mFinder.PageSpan(previousSection) + 1;
                }

                foreach (HeaderFooter headerFooter in previousHeaderFooters)
                {
                    {
                        HeaderFooter newHeaderFooter = (HeaderFooter)previousHeaderFooters[headerFooter.HeaderFooterType].Clone(true);
                        section.HeadersFooters.Add(newHeaderFooter);
                        newHeaderFooter.Range.UpdateFields();
                    }
                }
            }
        }
    }*/

	private ArrayList FindChildSplitPositions(CompositeNode node) throws Exception {
		// 一个节点可以跨多个多页，因此返回一个分割位置的列表。分割 node是下一页上的第一个节点。
		ArrayList splitList = new ArrayList();

		int startingPage = mFinder.GetPage(node);

		Node[] childNodes = node.getNodeType() == NodeType.SECTION ? ((Section) node).getBody().getChildNodes().toArray() : node.getChildNodes().toArray();

		Run runSplit = null;
		boolean isProcessing = false;

		for (Node childNode : childNodes) {
			int pageNum = mFinder.GetPage(childNode);

			// 如果子节点的页面发生了变化，那么这就是拆分位置。添加 这个列表.
			if (pageNum > startingPage) {
				splitList.add(childNode);
				startingPage = pageNum;
				runSplit = null;
			}

			if (splitRunsStart.contains(childNode))
				isProcessing = true;

			// 如果这个运行被分割，那么重新将它合并到分割位置
			if (isProcessing) {
				if (runSplit == null) {
					runSplit = (Run) childNode;
				} else {
					runSplit.setText(runSplit.getText() + childNode.getRange().getText());
					childNode.remove();
				}

				if (splitRunsEnd.contains(childNode))
					isProcessing = false;
			}

			if (mFinder.PageSpan(childNode) > 0)
				mFinder.AddPageNumbersForNode(childNode, pageNum, pageNum);
		}

		// 将复合材料向后拆分，以使克隆的节点按正确的顺序排列.
		Collections.reverse(splitList);

		return splitList;
	}

	private CompositeNode SplitCompositeAtNode(CompositeNode baseNode, Node targetNode) throws Exception {
		CompositeNode cloneNode = (CompositeNode) baseNode.deepClone(false);

		Node node = targetNode;
		int currentPageNum = mFinder.GetPage(baseNode);

		// 将在下一页中找到的所有节点移动到复制的节点中。这将分割节点.
		if (baseNode.getNodeType() != NodeType.ROW) {
			Node nextNode = null;
			CompositeNode composite = cloneNode;

			if (baseNode.getNodeType() == NodeType.SECTION) {
				cloneNode = (CompositeNode) baseNode.deepClone(true);
				Section section = (Section) cloneNode;
				section.getBody().removeAllChildren();

				composite = section.getBody();
			}

			while (node != null) {
				nextNode = node.getNextSibling();
				composite.appendChild(node);
				node = nextNode;
			}
		} else {
			// 如果我们处理的是一行，那么我们需要为克隆的行添加虚拟单元格.
			int targetPageNum = mFinder.GetPage(targetNode);
			Node[] childNodes = baseNode.getChildNodes().toArray();

			for (Node childNode : childNodes) {
				int pageNum = mFinder.GetPage(childNode);

				if (mFinder.GetPage(childNode) == targetPageNum) {
					cloneNode.getLastChild().remove();
					cloneNode.appendChild(childNode);
				} else if (mFinder.GetPage(childNode) == currentPageNum) {
					cloneNode.appendChild(childNode.deepClone(false));
					if (cloneNode.getLastChild().getNodeType() != NodeType.CELL)
						((CompositeNode) cloneNode.getLastChild())
								.appendChild(((CompositeNode) childNode).getFirstChild().deepClone(false));// FIXME
				}
			}
		}

		// 在原始节点之后插入分割节点.
		baseNode.getParentNode().insertAfter(cloneNode, baseNode);

		// 更新基本节点的新页号和克隆节点，包括它的decen.
		
		int currentEndPageNum = mFinder.GetPageEnd(baseNode);
		
		mFinder.AddPageNumbersForNode(baseNode, currentPageNum, currentEndPageNum - 1);
		
		UpdatePageNumbersOfSplitNode(cloneNode, currentEndPageNum);

		return cloneNode;
	}

	private int SplitRunsAcrossPages(Document doc) throws Exception {
		Node[] nodes = doc.getChildNodes(NodeType.RUN, true).toArray();
		for (Node node : nodes) {
			Run run = (Run) node;
			if (mFinder.PageSpan(run) > 0) {
				Run currentRun = run;
				splitRunsStart.add(run);

				while (currentRun.getText().length() > 1)
					currentRun = SplitRun(currentRun, 1);

				splitRunsEnd.add(currentRun);
			}
		}
		return splitRunsStart.size();
	}

	private Run SplitRun(Run run, int position) throws Exception {

		Run afterRun = (Run) run.deepClone(true);

		afterRun.setText(run.getText().substring(position));

		run.setText(run.getText().substring(0, position));

		run.getParentNode().insertAfter(afterRun, run);

		return afterRun;
	}

	private void UpdatePageNumbersOfSplitNode(CompositeNode composite, int updatedPage) {
		//将基节点和缩进更新为新的页码。这只会 当克隆的组合被拆分为一个页面时，请将其作为一个页面。
		mFinder.AddPageNumbersForNode(composite, updatedPage, updatedPage);
		for (Node node : composite.getChildNodes(NodeType.ANY, true).toArray())
			mFinder.AddPageNumbersForNode(node, updatedPage, updatedPage);
	}

    private PageNumberFinder mFinder;
    private boolean mIsSplitSections;
    private ArrayList splitRunsStart = new ArrayList();
    private ArrayList splitRunsEnd = new ArrayList();
}
