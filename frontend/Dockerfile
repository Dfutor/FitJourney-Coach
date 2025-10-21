FROM node:20
WORKDIR /app

COPY package*.json ./
RUN npm install

COPY . .
EXPOSE 5173
ENV VITE_API_URL=${VITE_API_URL}
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "5173"]
