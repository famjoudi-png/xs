/**
 * X Studio Universal Web Platform - Configuration
 * Centralized configuration management for all environments
 */

require('dotenv').config();

module.exports = {
  // Server Configuration
  server: {
    port: process.env.PORT || 3000,
    host: process.env.HOST || '0.0.0.0',
    env: process.env.NODE_ENV || 'development',
    trustProxy: true
  },

  // Security Configuration
  security: {
    jwtSecret: process.env.JWT_SECRET || 'xstudio-super-secret-jwt-key-change-in-production',
    jwtExpiresIn: process.env.JWT_EXPIRES_IN || '7d',
    jwtRefreshExpiresIn: process.env.JWT_REFRESH_EXPIRES_IN || '30d',
    bcryptRounds: parseInt(process.env.BCRYPT_ROUNDS) || 12,
    rateLimitWindowMs: parseInt(process.env.RATE_LIMIT_WINDOW_MS) || 15 * 60 * 1000, // 15 minutes
    rateLimitMaxRequests: parseInt(process.env.RATE_LIMIT_MAX_REQUESTS) || 100,
    corsOrigins: process.env.CORS_ORIGINS?.split(',') || ['http://localhost:3000', 'http://localhost:3001', 'https://joudipeyman-cmd.github.io'],
    helmet: {
      contentSecurityPolicy: false, // Allow inline scripts for dynamic content
      crossOriginEmbedderPolicy: false
    }
  },

  // Database Configuration
  database: {
    type: process.env.DB_TYPE || 'file', // 'file', 'mongodb', 'postgresql'
    filePath: process.env.DB_FILE_PATH || './data/store.json',
    // MongoDB (future)
    mongoUri: process.env.MONGODB_URI || 'mongodb://localhost:27017/xstudio',
    // PostgreSQL (future)
    postgresUrl: process.env.POSTGRES_URL || 'postgresql://user:pass@localhost:5432/xstudio'
  },

  // Vector Database (ChromaDB)
  vectorDb: {
    host: process.env.CHROMA_HOST || 'localhost',
    port: parseInt(process.env.CHROMA_PORT) || 8000,
    collectionName: process.env.CHROMA_COLLECTION || 'xstudio_knowledge',
    embeddingModel: process.env.EMBEDDING_MODEL || 'Xenova/bge-m3',
    maxResults: parseInt(process.env.RAG_MAX_RESULTS) || 5,
    similarityThreshold: parseFloat(process.env.RAG_SIMILARITY_THRESHOLD) || 0.7
  },

  // AI/LLM Configuration
  ai: {
    // LiteLLM / Ollama
    litellmBaseUrl: process.env.LITELLM_BASE_URL || 'http://localhost:4001/v1',
    litellmApiKey: process.env.LITELLM_API_KEY || 'sk-local',
    defaultModel: process.env.DEFAULT_MODEL || 'qwen3:8b',
    models: {
      chat: process.env.CHAT_MODEL || 'qwen3:8b',
      embedding: process.env.EMBEDDING_MODEL || 'Xenova/bge-m3',
      reasoning: process.env.REASONING_MODEL || 'qwen3:14b',
      vision: process.env.VISION_MODEL || 'llava:7b'
    },
    maxTokens: parseInt(process.env.MAX_TOKENS) || 8192,
    temperature: parseFloat(process.env.TEMPERATURE) || 0.7,
    topP: parseFloat(process.env.TOP_P) || 0.9
  },

  // Cache Configuration
  cache: {
    ttl: parseInt(process.env.CACHE_TTL) || 300, // 5 minutes default
    checkPeriod: parseInt(process.env.CACHE_CHECK_PERIOD) || 600, // 10 minutes
    maxKeys: parseInt(process.env.CACHE_MAX_KEYS) || 1000
  },

  // WebSocket Configuration
  websocket: {
    pingInterval: 25000,
    pingTimeout: 20000,
    maxPayload: 10 * 1024 * 1024, // 10MB
    corsOrigins: process.env.WS_CORS_ORIGINS?.split(',') || ['http://localhost:3000', 'http://localhost:3001']
  },

  // File Upload Configuration
  upload: {
    maxFileSize: parseInt(process.env.MAX_FILE_SIZE) || 50 * 1024 * 1024, // 50MB
    allowedMimeTypes: [
      'image/jpeg', 'image/png', 'image/webp', 'image/gif', 'image/svg+xml',
      'video/mp4', 'video/webm', 'video/quicktime',
      'audio/mpeg', 'audio/wav', 'audio/ogg',
      'application/pdf',
      'application/msword',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      'text/plain', 'text/markdown',
      'application/json'
    ],
    uploadDir: process.env.UPLOAD_DIR || './uploads',
    thumbnailSizes: {
      small: { width: 150, height: 150 },
      medium: { width: 400, height: 400 },
      large: { width: 800, height: 800 }
    }
  },

  // Email Configuration (future)
  email: {
    host: process.env.SMTP_HOST || 'smtp.gmail.com',
    port: parseInt(process.env.SMTP_PORT) || 587,
    secure: false,
    auth: {
      user: process.env.SMTP_USER,
      pass: process.env.SMTP_PASS
    },
    from: process.env.EMAIL_FROM || 'noreply@xstudio.io'
  },

  // Logging Configuration
  logging: {
    level: process.env.LOG_LEVEL || 'info',
    dir: process.env.LOG_DIR || './logs',
    maxSize: '20m',
    maxFiles: '14d',
    format: 'json'
  },

  // Feature Flags
  features: {
    enableRAG: process.env.ENABLE_RAG !== 'false',
    enableWebSocket: process.env.ENABLE_WEBSOCKET !== 'false',
    enableAuth: process.env.ENABLE_AUTH !== 'false',
    enableRateLimit: process.env.ENABLE_RATE_LIMIT !== 'false',
    enableCache: process.env.ENABLE_CACHE !== 'false',
    enableMetrics: process.env.ENABLE_METRICS !== 'false',
    enableSwagger: process.env.ENABLE_SWAGGER !== 'false'
  },

  // External Services
  external: {
    firebase: {
      apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY,
      authDomain: process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN,
      projectId: process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID,
      storageBucket: process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET,
      messagingSenderId: process.env.NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID,
      appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID
    }
  }
};