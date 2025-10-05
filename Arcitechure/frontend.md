# Frontend

Минимальное SPA на React + Vite для демонстрации real‑time обновлений карточки аукциона через SSE и просмотра списка аукционов.

- Источник: `frontend/`
- API утилиты: `frontend/src/api.ts`
- Главная страница: `frontend/src/App.tsx`

Переменные окружения:
- `VITE_API_BASE` — базовый URL API (в компоуз указывает на `http://api-gateway:8080`)

Сборка и запуск:
- Dockerfile собирает статику и обслуживает через Nginx (порт 3000 на хосте)
