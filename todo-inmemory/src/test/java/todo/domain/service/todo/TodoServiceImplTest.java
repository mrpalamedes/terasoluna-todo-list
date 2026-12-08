package todo.domain.service.todo;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.terasoluna.gfw.common.exception.BusinessException;
import org.terasoluna.gfw.common.exception.ResourceNotFoundException;

import todo.domain.model.Todo;
import todo.domain.repository.todo.TodoRepository;

@RunWith(MockitoJUnitRunner.class)
public class TodoServiceImplTest {

    @Mock
    TodoRepository todoRepository;

    @InjectMocks
    TodoServiceImpl todoService;

    @Test
    public void create_success() {
        // given
        when(todoRepository.countByFinished(false)).thenReturn(0L);
        Todo input = new Todo();
        input.setTodoTitle("Belajar TERASOLUNA");

        // when
        Todo result = todoService.create(input);

        // then
        assertThat(result.getTodoId(), is(notNullValue()));
        assertThat(result.getCreatedAt(), is(notNullValue()));
        assertThat(result.isFinished(), is(false));
        verify(todoRepository).create(result);
    }

    @Test
    public void create_E001_whenUnfinishedIsMax() {
        when(todoRepository.countByFinished(false)).thenReturn(5L);

        try {
            todoService.create(new Todo());
            fail("BusinessException harusnya dilempar");
        } catch (BusinessException e) {
            assertThat(e.getResultMessages().getList().get(0).getText(),
                    containsString("[E001]"));
        }
        verify(todoRepository, never()).create(any(Todo.class));
    }

    // ===== finish =====

    @Test
    public void finish_success() {
        Todo todo = new Todo();
        todo.setTodoId("1");
        todo.setFinished(false);
        when(todoRepository.findById("1")).thenReturn(Optional.of(todo));

        Todo result = todoService.finish("1");

        assertThat(result.isFinished(), is(true));
        verify(todoRepository).update(todo);
    }

    @Test
    public void finish_E002_whenAlreadyFinished() {
        Todo todo = new Todo();
        todo.setTodoId("1");
        todo.setFinished(true);
        when(todoRepository.findById("1")).thenReturn(Optional.of(todo));

        try {
            todoService.finish("1");
            fail("BusinessException harusnya dilempar");
        } catch (BusinessException e) {
            assertThat(e.getResultMessages().getList().get(0).getText(),
                    containsString("[E002]"));
        }
        verify(todoRepository, never()).update(any(Todo.class));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void finish_E404_whenNotFound() {
        when(todoRepository.findById("x")).thenReturn(Optional.empty());

        todoService.finish("x");
    }

    @Test
    public void delete_success() {
        Todo todo = new Todo();
        todo.setTodoId("1");
        when(todoRepository.findById("1")).thenReturn(Optional.of(todo));

        todoService.delete("1");

        verify(todoRepository).delete(todo);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void delete_E404_whenNotFound() {
        when(todoRepository.findById("x")).thenReturn(Optional.empty());

        todoService.delete("x");
    }
}