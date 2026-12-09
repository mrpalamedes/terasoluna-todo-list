CREATE TABLE IF NOT EXISTS todo (
    todo_id    VARCHAR(36) PRIMARY KEY,  -- UUID dari TodoServiceImpl
    todo_title VARCHAR(30),              -- sama dengan @Size(max = 30) di TodoForm
    finished   BOOLEAN,
    created_at TIMESTAMP
);
