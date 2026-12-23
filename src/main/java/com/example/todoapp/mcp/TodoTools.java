package com.example.todoapp.mcp;

import java.time.LocalDate;
import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.example.todoapp.Todo;
import com.example.todoapp.TodoService;
import com.example.todoapp.api.TodoDto;

@Component
public class TodoTools {

    private final TodoService todoService;

    public TodoTools(TodoService todoService) {
        this.todoService = todoService;
    }

    @McpTool(name = "list_todos", description = "やることの一覧を返す（期間・ジャンルで絞れる）")
    public List<TodoDto> listTodos(
            @McpToolParam(required = false, description = "やることの名前で絞る言葉") String keyword,
            @McpToolParam(required = false, description = "ジャンル") String category,
            @McpToolParam(required = false, description = "期間の開始日（yyyy-MM-dd）") String from,
            @McpToolParam(required = false, description = "期間の終了日（yyyy-MM-dd）") String to) {
        LocalDate fromDate = from == null ? null : LocalDate.parse(from);
        LocalDate toDate = to == null ? null : LocalDate.parse(to);
        return todoService.search(keyword, category, "asc", fromDate, toDate)
                .stream()
                .map(TodoDto::from)
                .toList();
    }

    @McpTool(name = "get_todo", description = "やることを1件返す")
    public TodoDto getTodo(
            @McpToolParam(required = true, description = "やることのid") Long id) {
        Todo todo = todoService.findById(id);
        return todo == null ? null : TodoDto.from(todo);
    }

    @McpTool(name = "add_todo", description = "やることを1件足す")
    public TodoDto addTodo(
            @McpToolParam(required = true, description = "やることの名前") String title,
            @McpToolParam(required = true, description = "ジャンル") String category,
            @McpToolParam(required = true, description = "優先度") Integer priority,
            @McpToolParam(required = false, description = "メモ") String detail,
            @McpToolParam(required = false, description = "期限（yyyy-MM-dd）") String dueDate) {
        validateCategory(category);
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setCategory(category);
        todo.setPriority(priority);
        todo.setDetail(detail);
        todo.setDueDate(dueDate == null ? null : LocalDate.parse(dueDate));
        todo.setCompleted(false);
        todoService.create(todo);
        return TodoDto.from(todoService.findById(todo.getId()));
    }

    @McpTool(name = "update_todo", description = "やることを1件直す（期限を変えるのもこれ）")
    public TodoDto updateTodo(
            @McpToolParam(required = true, description = "やることのid") Long id,
            @McpToolParam(required = false, description = "やることの名前") String title,
            @McpToolParam(required = false, description = "ジャンル") String category,
            @McpToolParam(required = false, description = "優先度") Integer priority,
            @McpToolParam(required = false, description = "メモ") String detail,
            @McpToolParam(required = false, description = "期限（yyyy-MM-dd）") String dueDate) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("指定されたやることは見つかりません: " + id);
        }
        if (title != null) todo.setTitle(title);
        if (category != null) {
            validateCategory(category);
            todo.setCategory(category);
        }
        if (priority != null) todo.setPriority(priority);
        if (detail != null) todo.setDetail(detail);
        if (dueDate != null) todo.setDueDate(LocalDate.parse(dueDate));
        todoService.update(todo);
        return TodoDto.from(todoService.findById(id));
    }

    @McpTool(name = "complete_todo", description = "やることを完了にする")
    public TodoDto completeTodo(
            @McpToolParam(required = true, description = "やることのid") Long id) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("指定されたやることは見つかりません: " + id);
        }
        todo.setCompleted(true);
        todoService.update(todo);
        return TodoDto.from(todoService.findById(id));
    }

    @McpTool(name = "delete_todo", description = "やることを1件消す")
    public boolean deleteTodo(
            @McpToolParam(required = true, description = "やることのid") Long id) {
        return todoService.delete(id) > 0;
    }

    private void validateCategory(String category) {
        if (!List.of("デザイン", "マーケティング", "プログラミング", "資格", "就職活動").contains(category)) {
            throw new IllegalArgumentException("指定されたジャンルは使えません: " + category);
        }
    }
}
