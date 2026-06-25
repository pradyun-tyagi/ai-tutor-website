import type { NextRequest } from 'next/server';
import { NextResponse } from 'next/server';

export function middleware(request: NextRequest) {
  if (request.nextUrl.pathname.startsWith('/api/')) {
    const url = request.nextUrl.clone();
    url.hostname = 'localhost';
    url.port = '8080';
    url.protocol = 'http:';
    return NextResponse.rewrite(url);
  }

  return NextResponse.next();
}
