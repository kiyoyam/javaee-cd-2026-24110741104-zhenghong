// API seeding helpers for the round-3 UI regression tests.
// Uses only Node 18+ built-in fetch; no extra HTTP client dependency.

const API_BASE = process.env.API_BASE_URL || 'http://127.0.0.1:8080/api';
const USER_PASSWORD = 'e2ePass123';

async function call(method, path, { token, body } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json; charset=utf-8';
  if (token) headers.Authorization = 'Bearer ' + token;
  const response = await fetch(API_BASE + path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  });
  const text = await response.text();
  let payload;
  try {
    payload = text ? JSON.parse(text) : {};
  } catch {
    payload = text;
  }
  if (response.status !== 200 || !payload || payload.code !== 200) {
    throw new Error(`${method} ${path} failed: HTTP ${response.status} ${text.slice(0, 500)}`);
  }
  return payload.data;
}

function randomDigits() {
  return String(Math.floor(Math.random() * 900000) + 100000);
}

function uniqueName(prefix) {
  return `${prefix}${Date.now().toString().slice(-6)}${Math.floor(Math.random() * 90 + 10)}`;
}

async function register(role, prefix) {
  const username = uniqueName(prefix);
  const data = await call('POST', '/auth/register', {
    body: { username, password: USER_PASSWORD, nickname: username, role }
  });
  return { username, password: USER_PASSWORD, token: data.token };
}

function recharge(token, amount) {
  return call('POST', '/auth/recharge', { token, body: { amount } });
}

function publish(token, title, reward = 2) {
  return call('POST', '/tasks', {
    token,
    body: {
      title,
      description: 'round3 UI automated regression',
      category: 'OTHER',
      reward,
      pickupAddress: 'A 点',
      deliveryAddress: 'B 点'
    }
  });
}

function accept(token, taskId) {
  return call('POST', `/tasks/${taskId}/accept`, { token, body: {} });
}

function start(token, taskId) {
  return call('POST', `/tasks/${taskId}/start`, { token, body: {} });
}

function finish(token, taskId) {
  return call('POST', `/tasks/${taskId}/finish`, { token, body: {} });
}

function confirm(token, taskId) {
  return call('POST', `/tasks/${taskId}/confirm`, { token, body: {} });
}

function evaluate(token, taskId, tags, content) {
  return call('POST', '/evaluations', {
    token,
    body: {
      taskId,
      rating: 5,
      speedRating: 5,
      serviceRating: 5,
      qualityRating: 4,
      content,
      tags,
      anonymous: false
    }
  });
}

async function completeAndEvaluate({ publisherToken, runnerToken, title, tags, reward = 2 }) {
  const task = await publish(publisherToken, title, reward);
  await accept(runnerToken, task.id);
  await start(runnerToken, task.id);
  await finish(runnerToken, task.id);
  await confirm(publisherToken, task.id);
  await evaluate(publisherToken, task.id, tags, `E2E evaluation for ${title}`);
  return task;
}

/**
 * Creates `count` completed tasks evaluated by a student to a runner, so the runner
 * has `count` received evaluations. Each evaluation has one unique tag, making the
 * expected filtered record deterministic even if database ordering ties on seconds.
 */
async function seedReceivedEvaluations(count = 9) {
  const suffix = randomDigits();
  const publisher = await register('STUDENT', 'e2eP');
  const runner = await register('RUNNER', 'e2eR');
  await recharge(publisher.token, count * 3 + 50);

  const tags = [];
  const titles = [];
  for (let i = 0; i < count; i++) {
    const tag = `E2E标签${i + 1}`;
    const title = `E2E标签任务${i + 1}-${suffix}`;
    await completeAndEvaluate({
      publisherToken: publisher.token,
      runnerToken: runner.token,
      title,
      tags: [tag]
    });
    tags.push(tag);
    titles.push(title);
  }

  // Page 2 is whatever the server returns for page=2&size=8. Pick a page-1 record
  // whose unique tag is not on that page, so a page-2->tag click must reset to page 1.
  const page2 = await call('GET', '/evaluations/received?page=2&size=8', { token: runner.token });
  const page2Titles = new Set((page2.records || []).map((r) => r.taskTitle));
  const filterIndex = titles.findIndex((title) => !page2Titles.has(title));
  if (filterIndex < 0) throw new Error('cannot find a page-1 evaluation for tag filter test');
  return {
    runner,
    titles,
    tags,
    filterTag: tags[filterIndex],
    filterTitle: titles[filterIndex],
    page2Titles: [...page2Titles]
  };
}

module.exports = {
  API_BASE,
  USER_PASSWORD,
  call,
  register,
  recharge,
  publish,
  accept,
  start,
  finish,
  confirm,
  evaluate,
  completeAndEvaluate,
  seedReceivedEvaluations
};
