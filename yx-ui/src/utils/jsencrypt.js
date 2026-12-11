/**
 * 登录密码 RSA 加密，公钥与后端 YxRsaUtils.publicKey 配套
 */
import JSEncrypt from 'jsencrypt'

const publicKey = 'MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQYXbpMz8CxAmyhQcmLkYNe2Ef49NaE2sW67v+9zDGwDoD3dDmqr70PqbFjgXhV6FuM1yLg0lzTdV45Ze2q42R+5/Uwi2M78cXL2ef/wukMc9LIRuZYFWJ/BPqE2BN8SUns7/B1T0BMe6rW1YxzsCXEuBGiNHrNU6Ajuenkpe3YwIDAQAB'

export function encrypt(txt) {
  const encryptor = new JSEncrypt()
  encryptor.setPublicKey(publicKey)
  return encryptor.encrypt(txt)
}
