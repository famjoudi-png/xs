/**
 * Winston Structured Logger
 * JSON format برای production، pretty print برای development
 * هر log شامل timestamp + level + message + context
 */
import winston from 'winston';
export declare const logger: winston.Logger;
export declare const morganStream: {
    write: (message: string) => void;
};
//# sourceMappingURL=logger.d.ts.map