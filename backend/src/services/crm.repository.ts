/**
 * CRM Contacts & Activities Repository
 * Handles customer contacts, communications, logs, and interaction history.
 */

import { BaseRepository } from './base.repository.js';
import {
  crmContactSchema,
  crmActivitySchema,
  type CRMContact,
  type CRMActivity,
} from '../models/schemas.js';
import { Collections } from '../utils/constants.js';

export class CRMContactRepository extends BaseRepository<CRMContact> {
  constructor() {
    super(Collections.CRM_CONTACTS, crmContactSchema);
  }

  async findByEmail(email: string): Promise<CRMContact | null> {
    const res = await this.findMany({
      filters: [{ field: 'email', op: '==', value: email }],
      limit: 1,
    });
    return res.data[0] || null;
  }
}

export class CRMActivityRepository extends BaseRepository<CRMActivity> {
  constructor() {
    super(Collections.CRM_ACTIVITIES, crmActivitySchema);
  }

  async findByContact(contactId: string) {
    return this.findMany({
      filters: [{ field: 'contactId', op: '==', value: contactId }],
      orderBy: { field: 'createdAt', direction: 'desc' },
    });
  }

  async markComplete(activityId: string): Promise<CRMActivity> {
    return this.update(activityId, {
      completedAt: new Date(),
    });
  }
}

export const crmContactRepository = new CRMContactRepository();
export const crmActivityRepository = new CRMActivityRepository();
