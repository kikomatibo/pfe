# Stage 1: Build Angular app
FROM node:24.10.0-alpine AS build

WORKDIR /app

# The context (root) is the parent folder (wfm-project/).
# We copy the package files from the 'apps/frontend' subdirectory.
COPY apps/frontend/package*.json ./

# install dependencies reproducibly
RUN npm ci

# copy the entire frontend app
COPY apps/frontend/ ./

# build app (angular.json default project is "frontend", output => dist/frontend)
# Assuming the build output is placed directly in /app/dist/frontend
RUN npm run build --configuration=production

# Stage 2: Serve with nginx
FROM nginx:alpine

# 1. FIX: Copy custom nginx config BEFORE copying the app files.
# The path is relative to the build context (wfm-project/):
# infrastructure/docker-images/nginx.conf
COPY infrastructure/docker-images/nginx.conf /etc/nginx/conf.d/default.conf

# 2. FIX: We now target the 'browser' subdirectory which contains the final static assets.
COPY --from=build /app/dist/frontend/browser/ /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]