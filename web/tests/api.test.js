const http = require('http');
const app = require('../server/server');
const db = require('../server/db');

let server;
const PORT = 3099;

function request(method, path, body = null) {
  return new Promise((resolve, reject) => {
    const options = {
      hostname: '127.0.0.1',
      port: PORT,
      path: path,
      method: method,
      headers: {
        'Content-Type': 'application/json'
      }
    };

    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try {
          const parsed = JSON.parse(data);
          resolve({ status: res.statusCode, data: parsed });
        } catch (e) {
          resolve({ status: res.statusCode, text: data });
        }
      });
    });

    req.on('error', reject);
    if (body) {
      req.write(JSON.stringify(body));
    }
    req.end();
  });
}

async function runTests() {
  console.log('🧪 Starting Studio X Universal Web Platform Automated Tests...\n');
  let passed = 0;
  let failed = 0;

  function assert(condition, testName) {
    if (condition) {
      console.log(`  ✅ PASS: ${testName}`);
      passed++;
    } else {
      console.error(`  ❌ FAIL: ${testName}`);
      failed++;
    }
  }

  // Start temporary server
  await new Promise((resolve) => {
    server = app.listen(PORT, resolve);
  });

  try {
    // Test 1: Health Endpoint
    const health = await request('GET', '/api/health');
    assert(health.status === 200 && health.data.status === 'ok', 'GET /api/health returns 200 OK');

    // Test 2: System Stats & 86 Markdown Docs Indexing
    const stats = await request('GET', '/api/stats');
    assert(stats.status === 200 && stats.data.governanceDocs >= 70, `Knowledge Engine indexed ${stats.data.governanceDocs} governance docs`);
    assert(stats.data.hubs === 8, '8 Hubs registered in database');
    assert(stats.data.aiAgents === 30, '30 AI Agents Mesh loaded in database');

    // Test 3: Hubs & 5 Service Families
    const hubs = await request('GET', '/api/hubs');
    assert(hubs.status === 200 && hubs.data.length === 8, 'GET /api/hubs returns 8 Hubs');

    const services = await request('GET', '/api/hubs/meta/services');
    assert(services.status === 200 && services.data.length === 5, 'GET /api/hubs/meta/services returns 5 Service Families');

    // Test 4: Lead Intake Submission & Code Generation
    const newLead = await request('POST', '/api/leads', {
      clientName: "شرکت تست خودکار",
      contactPerson: "آزمون‌گر سیستم",
      email: "test@xstudio.io",
      phone: "09120000000",
      projectTitle: "پروژه تست اعتبارسنجی سرور",
      selectedHubs: ["X Architectury", "X AI Lab"],
      budgetTier: "استاندارد"
    });
    assert(newLead.status === 201 && newLead.data.lead.code.startsWith('XST-LEAD-'), `POST /api/leads creates lead with code: ${newLead.data.lead?.code}`);

    // Test 5: Lead to Project Conversion & 15-Phase Advance
    const convert = await request('POST', `/api/leads/${newLead.data.lead.id}/convert`, {
      title: "پروژه تبدیل‌شده تست",
      hubId: "hub-architectury"
    });
    assert(convert.status === 200 && convert.data.project.code.startsWith('XST-PRJ-'), `Lead converted to 15-phase project: ${convert.data.project?.code}`);

    const projectId = convert.data.project.id;
    const advance = await request('POST', `/api/projects/${projectId}/advance`, {
      approvedBy: "Automated QA"
    });
    assert(advance.status === 200 && advance.data.project.currentPhaseIndex === 2, 'Project advanced to Phase 2 (Brand & Market Intel)');

    // Test 6: AI Agent Prompt Execution
    const agentRun = await request('POST', '/api/agents/agt-architect/run', {
      prompt: "تحلیل هویت برند و کهن‌الگو برای پلتفرم جدید"
    });
    assert(agentRun.status === 200 && agentRun.data.result.response.includes('Brand Architect'), 'POST /api/agents/agt-architect/run executed successfully');

    // Test 7: Knowledge Graph Doc Search
    const docSearch = await request('GET', '/api/knowledge/documents?query=blueprint');
    assert(docSearch.status === 200 && docSearch.data.length > 0, `Search query for 'blueprint' found ${docSearch.data.length} docs`);

    // Test 8: CMS Passkey Verification
    const authOk = await request('POST', '/api/cms/auth/verify-passkey', { passkey: "xstudio2026" });
    assert(authOk.status === 200 && authOk.data.success === true, 'CMS passkey verification succeeds');

    const authFail = await request('POST', '/api/cms/auth/verify-passkey', { passkey: "wrong_key" });
    assert(authFail.status === 401, 'CMS rejects invalid passkey');

    // Test 9: Cursor IDE Data Export
    const cursorExport = await request('GET', '/api/export/cursor');
    assert(cursorExport.status === 200 && cursorExport.data.manifest.system === "Studio X Universal Content OS", 'GET /api/export/cursor generates unified IDE package');

    // Test 10: ERP Financials
    const finance = await request('GET', '/api/erp/finance');
    assert(finance.status === 200 && finance.data.revenueStreams.length === 6, 'GET /api/erp/finance returns 6 revenue streams');

  } catch (err) {
    console.error('Test execution failed:', err);
    failed++;
  } finally {
    server.close();
  }

  console.log(`\n========================================`);
  console.log(`📊 Test Results: ${passed} Passed, ${failed} Failed`);
  console.log(`========================================\n`);

  if (failed > 0) {
    process.exit(1);
  }
}

if (require.main === module) {
  runTests();
}

module.exports = runTests;
